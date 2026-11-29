package @PACKAGE@.web;

import com.badlogic.gdx.Files.FileType;
import com.github.xpenatan.gdx.teavm.backends.shared.config.AssetFileHandle;
import com.github.xpenatan.gdx.teavm.backends.shared.config.builder.TeaBuilder;
import com.github.xpenatan.gdx.teavm.backends.web.config.backend.WebBackend;
import org.teavm.vm.TeaVMOptimizationLevel;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Objects;

/**
 * Compiles the browser launcher and copies the static entry page and MessagePack codec.
 */
public final class WebBuildTool {

    private static final String WEB_DIRECTORY = "webapp";
    private static final List<String> BACKEND_SCRIPTS = List.of("gdx.wasm.js", "howler.js");
    private static final List<String> SITE_FILES = List.of(
            "index.html", "browser.js", "msgpack.min.js", "MSGPACK-LICENSE.txt");

    private WebBuildTool() {
    }

    /**
     * Writes the browser bundle in the webapp subdirectory of the given build directory.
     *
     * @param args build directory, as configured by the web module's POM
     * @throws IOException if a site resource cannot be copied
     */
    public static void main(String[] args) throws IOException {
        Path output = Path.of(args[0]);
        var backend = new WebBackend()
                .setWebappFolderName(WEB_DIRECTORY)
                .setGenerateIndexHtml(false)
                .setWebAssembly(false)
                .setStartJettyAfterBuild(false);
        new TeaBuilder(backend)
                .setMainClass(WebLauncher.class.getName())
                .addAssets(new AssetFileHandle("com/badlogic/gdx/utils/lsans-15.fnt", FileType.Classpath))
                .addAssets(new AssetFileHandle("com/badlogic/gdx/utils/lsans-15.png", FileType.Classpath))
                .setOptimizationLevel(TeaVMOptimizationLevel.SIMPLE)
                .build(output.toFile());

        Path webRoot = output.resolve(WEB_DIRECTORY);
        if (!Files.isRegularFile(webRoot.resolve("app.js"))) {
            throw new IOException("TeaVM did not produce app.js in " + webRoot);
        }
        copyResources("/site/", webRoot, SITE_FILES);
        copyResources("/", webRoot.resolve("scripts"), BACKEND_SCRIPTS);
    }

    private static void copyResources(String resourcePath, Path directory, List<String> files) throws IOException {
        Files.createDirectories(directory);
        for (String file : files) {
            String resource = resourcePath + file;
            try (var source = Objects.requireNonNull(WebBuildTool.class.getResourceAsStream(resource), resource)) {
                Files.copy(source, directory.resolve(file), StandardCopyOption.REPLACE_EXISTING);
            }
        }
    }
}
