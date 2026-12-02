package @PACKAGE@.server;

import com.tenio.quarkus.TenioComponents;
import jakarta.enterprise.inject.Produces;
import jakarta.inject.Singleton;

import java.util.List;

/** Supplies the application's CDI beans to the TenIO lifecycle adapter. */
@Singleton
public class ServerComponents {

    @Produces
    @Singleton
    TenioComponents components(BoardService board, CommandPolicy policy, ConnectionHandler connection,
            UpdateCommand update) {
        return new TenioComponents(List.of(board, policy, connection, update));
    }
}
