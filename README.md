# How ready are five blockchain projects' Java libraries for quantum computers?

31 December 2026, by Kanaiya Thacker

## Result

Only Algorand's Java library can sign with a quantum-safe algorithm. The libraries of the other four that sign use elliptic-curve signatures only. A large quantum computer would break those signatures. No such computer is publicly known today.

| Project | Commit | Java files | Signatures | Quantum-safe signing |
| --- | --- | ---: | --- | --- |
| Algorand: java-algorand-sdk | 26ce6217 | 355 | Ed25519, Falcon-1024 | **Yes**, the app supplies the Falcon code |
| XRP Ledger: xrpl4j | 9dd791cb | 610 | Ed25519, ECDSA secp256k1 | No |
| Hedera: hiero-sdk-java | 06016d44 | 468 | Ed25519, ECDSA secp256k1 | No |
| Ethereum: Besu (Hyperledger) | 7c0b3058 | 3,062 | ECDSA secp256k1 or P-256 | No |
| Hyperledger Fabric: fabric-gateway (Java) | 41c004e | 72 | ECDSA, Ed25519 | No, other key types are refused (`Signers.java`) |
| Hyperledger Fabric: fabric-chaincode-java | cf490df | 122 | none, only SHA-256 | Does not sign |

"No" means that a search of the main code found no ML-DSA, SLH-DSA or Falcon. The hashes and ciphers found (SHA-2, SHA-3, Keccak, RIPEMD-160, AES) are weakened by quantum computers, not broken.

### Algorand

Algorand says native Falcon-1024 accounts launched on its main network in 2026 ([source](https://algorand.co/technology/post-quantum)). Support reached the Java library on 30 December 2026 ([pull request 944](https://github.com/algorand/java-algorand-sdk/pull/944)), after its latest release, 2.11.1 of 18 December. `Falcon1024AlgorandSigner.java` builds the transaction, but the app must bring its own Falcon implementation. Ordinary accounts in the library still use Ed25519.

## What to move first

1. **Encrypted data that others can record today.** It can be stored now and opened later.
   - Besu nodes agree on session keys with ECDH (`AbstractSECP256.java:143`, `SECP256K1.java:171`).
   - xrpl4j can encrypt token amounts with EC-ElGamal (`MptCryptoLibrary.java:69`). The network feature, `ConfidentialTransfer`, was **not enabled** on the XRP Ledger main network when checked on 31 December 2026, so there is still time to plan for this before amounts are recorded.
2. **Signatures.** They are at risk only once such a computer exists, but accounts and networks take years to move.
   - xrpl4j: `BcSignatureService.java:73-74`
   - hiero-sdk-java: `PrivateKeyED25519.java:238`, `PrivateKeyECDSA.java:237`
   - Besu: `AbstractSECP256.java:376`, `SECP256K1.java:211`
   - fabric-gateway: `PrivateKeySigner.java:28`
3. **Protocol parts set by the network.** Besu cannot replace KZG or the BLS12-381 precompiles alone (`KZGPointEvalPrecompiledContract.java`, `AbstractBLS12PrecompiledContract.java:163`). It also signs API tokens with RS256 (RSA) by default.

A client library cannot switch on its own: the network must accept the new signatures first.

## What the scanner missed or got wrong

The scan used sonar-cryptography (CBOMkit). Each row was checked in the source, and each fix was confirmed by scanning the project again. The pull requests are open and not yet reviewed.

| Project | Code | Scanner said | Correct | Fix |
| --- | --- | --- | --- | --- |
| hiero-sdk-java | `new SHA384Digest()` | SHA3-384 | SHA-384 | [Pull request 868](https://github.com/cbomkit/sonar-cryptography/pull/868) |
| xrpl4j | `Ed25519Signer::new` | nothing | Ed25519 | [Pull request 871](https://github.com/cbomkit/sonar-cryptography/pull/871) |
| hiero-sdk-java | `Ed25519.sign` and `verify` (static) | nothing | Ed25519 | [Pull request 869](https://github.com/cbomkit/sonar-cryptography/pull/869) |
| hiero-sdk-java, Besu | `new Keccak.Digest256()` | nothing | Keccak-256 | [Pull request 870](https://github.com/cbomkit/sonar-cryptography/pull/870) |
| Besu | `new RIPEMD160.Digest()`, `new SHA256.Digest()` | nothing | RIPEMD-160, SHA-256 | Same fix as the row above |
| fabric-gateway | `Signature.getInstance(algorithm, ...)` | nothing | ECDSA or Ed25519 | None yet |
| Besu | native secp256k1, KZG and BLS12-381 calls | nothing | see above | None yet |

Before these fixes, the scan listed no Ed25519 at all for xrpl4j and hiero-sdk-java, although both sign with it. An inventory is only as good as the tool behind it, so check it against the source.

## Method and limits

- `Scan.java` runs the scan. It needs `sonar-cryptography-lib` on the classpath and a list of dependency jars.
- Main Java sources only, no tests. The projects were not built, so some generated types were unresolved and findings may be missing.
- Native libraries, dependencies, servers and other languages were not scanned. Fabric's peers and Algorand's nodes are written in Go and are not covered.
- This is not a security audit and reports no vulnerability.
- A manual text search covered common algorithm names. An algorithm under an unusual name could be missed.
