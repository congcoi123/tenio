# TenIO Common data source reuse

The SDK includes a Java 7 source port of the supplied TenIO Common 1.0.0 data layer. It does not
maintain separate Zero or MessagePack wire encoders/decoders. `ZeroCodec` and `MessagePackCodec`
now delegate to the ported `ZeroUtility` and `MsgPackUtility` implementations.

## Included code

| Common package | SDK package | Purpose |
| --- | --- | --- |
| `com.tenio.common.data.zero` | `com.tenio.client.data.zero` | Zero types and collection contracts |
| `com.tenio.common.data.zero.implement` | `com.tenio.client.data.zero.implement` | Mutable and readonly collection implementations |
| `com.tenio.common.data.zero.utility` | `com.tenio.client.data.zero.utility` | Common Zero serializer/deserializer |
| `com.tenio.common.data.msgpack` | `com.tenio.client.data.msgpack` | Common MessagePack conversion |
| `com.tenio.common.data.msgpack.element` | `com.tenio.client.data.msgpack.element` | Common MessagePack map |
| `com.tenio.common.data` and `.common` | `com.tenio.client.data` and `.common` | Data contracts, factories, snapshots and generic containers |

Associated MessagePack exceptions are ported under `com.tenio.client.exception`. No Common
configuration, logger, server, scheduler or pool implementation is included. Packages are relocated
to prevent clashes when a desktop application also loads the Java 21 server libraries.

`common-source-manifest.json` records each source path and SHA-256 from the supplied Common source.
The MIT headers are retained. This is source reuse with a documented compatibility adaptation,
not a binary dependency on the Java 21 Common JAR.

## Java 7 adaptations

- Replace inferred locals, pattern matching, switch expressions and newer resource syntax with
  equivalent explicit Java 7 code.
- Remove `java.io.Serial` annotations and replace newer immutable-collection factories and numeric
  byte-width constants. Readonly snapshots remain detached and unmodifiable.
- Use MessagePack's Java 7-compatible `msgpack-core:0.8.24`. Its shipped classes target version 51.
  Maven shades it into the SDK as `com.tenio.client.internal.msgpack`, retaining its Apache 2.0 license.
- Bound MessagePack library value-tree construction before allocation/recursion, then reuse Common's
  conversion and typed-array normalization. Bounded packing uses the same Common conversion logic.
  These adaptations retain the SDK's network-input safeguards without another wire parser.

Core uses MessagePack 0.9.10; the SDK's version is chosen for the Java 7 runtime requirement.
Interoperability is checked through the actual server serializers and the real-server walkthrough.
Do not replace the bundled version with a Java 8-targeted JAR in a Java 7 application.

## Existing and native containers

The existing `DataMap`/`DataArray` convenience API remains supported. Its codecs adapt containers
to Common's model, delegate serialization, and adapt received values back to the existing SDK API.
This conversion creates intermediate containers; using native Zero/MessagePack roots for sending
avoids that convenience-container conversion. It does not avoid serialization itself.

Native Zero example:

```java
import com.tenio.client.data.DataUtility;
import com.tenio.client.data.zero.ZeroMap;

ZeroMap request = DataUtility.newZeroMap();
request.putShort("op", (short) 1);
request.putString("text", "Hello");
client.send(request); // The connection must use WireFormat.ZERO.
```

Native MessagePack example:

```java
import com.tenio.client.data.DataUtility;
import com.tenio.client.data.msgpack.element.MsgPackMap;

MsgPackMap request = DataUtility.newMsgMap();
request.put("op", Short.valueOf((short) 1));
request.put("text", "Hello");
client.send(request); // The connection must use WireFormat.MESSAGE_PACK.
```

The same roots can be used inside the standard UDP envelope. Received SDK messages still expose
`DataMap`/`DataArray`; applications needing native decoding can call the ported utilities directly.
Use `DebugText.format` for diagnostics: native Common collections are summarized without contents.
Native Common `toString()` methods retain their original Common behavior.

## Bounds and semantics

Common's limits apply in addition to the configured SDK packet bound: Zero lengths backed by signed
shorts are at most 32,767, a binary value is at most 8 MiB, a whole Zero payload is at most 16 MiB,
and nesting is bounded. Common's MessagePack collection bound and typed-array normalization remain.
SDK adapters reject malformed/unsupported values as `IOException`; direct Common APIs retain their
original exception contracts. Zero encoding uses Common's bounded buffer (up to 16 MiB) and checks
the lower configured SDK output limit after serialization. MessagePack output is bounded while packing.

## Updating the port

Compare changed Common data files against the recorded source hashes, apply the Java 7 adaptations,
then run the SDK Maven build, actual Java 7 unit tests and Core compatibility checks. Do not edit
Zero wire tags or MessagePack byte markers in the SDK codecs; those codecs are adapters only.
