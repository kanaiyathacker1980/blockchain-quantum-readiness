# How ready is the Java code of eight blockchain projects for quantum computers?

31 December 2026, by Kanaiya Thacker

## Result

Two of the eight can sign with a quantum-safe algorithm: **Algorand's** Java library, and **TRON's** node on a separate branch that is switched on only on a test network. The main code of the other six signs with elliptic-curve algorithms only. A large quantum computer would break those signatures. No such computer is publicly known today.

| Project | Commit | Java files | Signatures | Quantum-safe signing |
| --- | --- | ---: | --- | --- |
| Algorand: java-algorand-sdk | 26ce6217 | 355 | Ed25519, Falcon-1024 | **Yes**, the app supplies the Falcon code |
| XRP Ledger: xrpl4j | 9dd791cb | 610 | Ed25519, ECDSA secp256k1 | No |
| Hedera: hiero-sdk-java | 06016d44 | 468 | Ed25519, ECDSA secp256k1 | No |
| Ethereum: Besu (Hyperledger) | 7c0b3058 | 3,062 | ECDSA secp256k1 or P-256 | No |
| Hyperledger Fabric: fabric-gateway (Java) | 41c004e | 72 | ECDSA, Ed25519 | No, other key types are refused (`Signers.java`) |
| Hyperledger Fabric: fabric-chaincode-java | cf490df | 122 | none, only SHA-256 | Does not sign |
| TRON: java-tron | 7eef75b | 1,015 | ECDSA secp256k1 | Not in the main code. **Yes** on a separate branch, see below |
| Bitcoin: bitcoinj | 38dd76b | 295 | ECDSA secp256k1 | No |
| Ethereum: web3j | 217c6a3 | 586 | ECDSA secp256k1 | No |

"No" means that a search of the main code found no ML-DSA, SLH-DSA or Falcon. Hashes and ciphers such as SHA-2, SHA-3, Keccak, RIPEMD-160 and AES are weakened by quantum computers, not broken.

### Algorand

Algorand says native Falcon-1024 accounts launched on its main network in 2026 ([source](https://algorand.co/technology/post-quantum)). Support reached the Java library on 30 December 2026 ([pull request 944](https://github.com/algorand/java-algorand-sdk/pull/944)), after its latest release, 2.11.1 of 18 December. `Falcon1024AlgorandSigner.java` builds the transaction, but the app must bring its own Falcon implementation. Ordinary accounts in the library still use Ed25519.

### TRON

[Pull request 7149](https://github.com/tronprotocol/java-tron/pull/7149) added FN-DSA-512 (Falcon) and ML-DSA-44 signatures for transactions and blocks. It was merged on 8 December 2026 into the branch `release_post_quantum`, not into the main code. Both are off until the network votes for them. On 31 December 2026, the Nile test network reported FN-DSA-512 as on (`getAllowFnDsa512`) and gave no value for ML-DSA-44. The main network listed neither setting.

### Work in progress elsewhere

- **Besu:** a first step, registering quantum-safe keys on the network (EIP-8483), is merged on a development branch ([12211](https://github.com/besu-eth/besu/pull/12211)) and proposed for the main code ([12426](https://github.com/besu-eth/besu/pull/12426)). It does not change how transactions are signed.
- **xrpl4j:** ML-DSA-44 keys and signatures are [proposed](https://github.com/XRPLF/xrpl4j/issues/959) (by the author of this report). No code has been merged.

A search of the pull requests and issues in the other repositories above on 31 December 2026 found no such work.

## What to move first

1. **Encrypted data that others can record today.** It can be stored now and opened later.
   - Besu nodes agree on session keys with ECDH (`AbstractSECP256.java:143`, `SECP256K1.java:171`).
   - java-tron encrypts private TRC-20 transfers with a key agreed on an elliptic curve (`NoteEncryption.java:77`). The main network has this feature **on** (`getAllowShieldedTRC20Transaction`, checked on 31 December 2026), and a blockchain keeps its data for good. The new signatures do not change this.
   - xrpl4j can encrypt token amounts with EC-ElGamal (`MptCryptoLibrary.java:69`). The network feature, `ConfidentialTransfer`, was **not enabled** on the XRP Ledger main network when checked on 31 December 2026, so there is still time to plan for this before amounts are recorded.
2. **Signatures.** They are at risk only once such a computer exists, but accounts and networks take years to move.
   - xrpl4j: `BcSignatureService.java:73-74`
   - hiero-sdk-java: `PrivateKeyED25519.java:238`, `PrivateKeyECDSA.java:237`
   - Besu: `AbstractSECP256.java:376`, `SECP256K1.java:211`
   - fabric-gateway: `PrivateKeySigner.java:28`
   - java-tron: `ECKey.java:792`
   - bitcoinj: `ECKey.java:736`
   - web3j: `ECKeyPair.java:53`, `HSMAwsKMSRequestProcessor.java:75`
3. **Protocol parts set by the network.** Besu cannot replace KZG or the BLS12-381 precompiles alone (`KZGPointEvalPrecompiledContract.java`, `AbstractBLS12PrecompiledContract.java:163`). It also signs API tokens with RS256 (RSA) by default. web3j uses KZG too (`BlobUtils.java:39`).

A client library cannot switch on its own: the network must accept the new signatures first.

## What the scanner missed or got wrong

The scan used sonar-cryptography (CBOMkit). Each row was checked in the source, and each fix was confirmed by scanning the project again. The pull requests are open and not yet reviewed.

| Project | Code | Scanner said | Correct | Fix |
| --- | --- | --- | --- | --- |
| hiero-sdk-java | `new SHA384Digest()` | SHA3-384 | SHA-384 | [Pull request 868](https://github.com/cbomkit/sonar-cryptography/pull/868) |
| xrpl4j | `Ed25519Signer::new` | nothing | Ed25519 | [Pull request 871](https://github.com/cbomkit/sonar-cryptography/pull/871) |
| hiero-sdk-java | `Ed25519.sign` and `verify` (static) | nothing | Ed25519 | [Pull request 869](https://github.com/cbomkit/sonar-cryptography/pull/869) |
| hiero-sdk-java, Besu, web3j, java-tron | `new Keccak.Digest256()` | nothing | Keccak-256 | [Pull request 870](https://github.com/cbomkit/sonar-cryptography/pull/870) |
| Besu | `new RIPEMD160.Digest()`, `new SHA256.Digest()` | nothing | RIPEMD-160, SHA-256 | Same fix as the row above |
| bitcoinj | `new SHA3.Digest256()` | nothing | SHA3-256 | Same fix as the row above |
| java-tron | `MessageDigest.getInstance("TRON-KECCAK-256", ...)`, a name TRON defines itself | nothing | Keccak-256 | None yet |
| java-tron | native calls for private transfers | nothing | elliptic-curve key agreement, ChaCha20-Poly1305 | None yet |
| fabric-gateway | `Signature.getInstance(algorithm, ...)` | nothing | ECDSA or Ed25519 | None yet |
| Besu | native secp256k1, KZG and BLS12-381 calls | nothing | see above | None yet |

Before these fixes, the scan listed no Ed25519 at all for xrpl4j and hiero-sdk-java, although both sign with it. An inventory is only as good as the tool behind it, so check it against the source.

## Method and limits

- `Scan.java` runs the scan. It needs `sonar-cryptography-lib` on the classpath and a list of dependency jars.
- Main Java sources only, no tests. The projects were not built, so some generated types were unresolved and findings may be missing.
- Native libraries, dependencies, servers and other languages were not scanned. Fabric's peers and Algorand's nodes are written in Go and are not covered.
- This is not a security audit and reports no vulnerability.
- A manual text search covered common algorithm names. An algorithm under an unusual name could be missed.
