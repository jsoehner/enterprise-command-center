## 🛡️ Cryptographic Bill of Materials (CBOM) & PQC Migration Assessment

**Format**: CycloneDX (v1.6) | **First-Party Code Crypto Assets**: 13 | **Total Tracked Crypto Assets**: 19

### 📊 Post-Quantum Migration Scorecard

| Metric | Count | Migration Status |
|---|---|---|
| **Post-Quantum Ready (PQC)** | **8** | 🟢 Quantum-Resistant (NIST FIPS 203/204/205) |
| **Quantum-Vulnerable (Backlog)** | **6** | 🔴 At Risk of 'Harvest Now, Decrypt Later' |
| **Classical Symmetric / Digest** | **5** | 🟡 Classical Security (Requires AES-256 / SHA-256+) |
| **Asymmetric PQC Migration Progress** | **57.1%** | (8 of 14 asymmetric/vulnerable primitives migrated) |

### 🎯 Cryptographic Supply Chain Coverage & Confidence

| Evaluation Layer | Coverage / Status | Audit Confidence Assessment |
|---|---|---|
| **First-Party Code (`src/`, `scripts/`)** | **100% Audited** (13 Crypto Primitive(s) Inventoried across Configuration (11), Java (30)) | 🟢 **HIGH** (Direct AST & SAST verified) |
| **Third-Party Supply Chain** | **57.0%** (57 of 100 dependencies cataloged) | 🟡 MEDIUM (Known profiles assimilated) |
| **Overall Audit Confidence Score** | **57.4%** | 🟡 MEDIUM (43 unassimilated supply chain dependencies) |

| **System OS Inventory** | **Pending Update** | 🟡 **Warning** (Local OS crypto components not yet inventoried) |

### ✅ Post-Quantum Ready Assets

| Component Name | Primitive | Key/Parameter Set | PQC Standard | Provenance / Location(s) |
|---|---|---|---|---|
| `ML-KEM-768` | kem | 768 | ML-KEM (FIPS 203) | First-Party Code (SAST/AST)<br>`src/main/java/com/camel/aggregator/service/PostQuantumCryptoService.java`<br>`src/main/java/com/camel/aggregator/service/PostQuantumCryptoService.java`<br>`src/main/resources/application-prod.yml:36`<br>`src/main/resources/application-prod.yml:37`<br>`src/main/resources/application.yml:96`<br>`src/main/resources/application.yml:97`<br>`src/main/java/com/camel/aggregator/config/PqcSecurityProviderConfig.java:39`<br>`src/main/java/com/camel/aggregator/routes/PqcRoute.java:41`<br>`src/main/java/com/camel/aggregator/routes/PqcRoute.java:60`<br>`src/main/java/com/camel/aggregator/service/PostQuantumCryptoService.java:29`<br>`src/main/java/com/camel/aggregator/service/PostQuantumCryptoService.java:43`<br>`src/main/java/com/camel/aggregator/service/PostQuantumCryptoService.java:45`<br>`src/main/java/com/camel/aggregator/service/PostQuantumCryptoService.java:46`<br>`src/main/java/com/camel/aggregator/service/PostQuantumCryptoService.java:58`<br>`src/main/java/com/camel/aggregator/service/PostQuantumCryptoService.java:61`<br>`src/main/java/com/camel/aggregator/service/PostQuantumCryptoService.java:63`<br>`src/main/java/com/camel/aggregator/service/PostQuantumCryptoService.java:89`<br>`src/main/java/com/camel/aggregator/service/PostQuantumCryptoService.java:92`<br>`src/main/java/com/camel/aggregator/service/PostQuantumCryptoService.java:94`<br>`src/main/java/com/camel/aggregator/service/PostQuantumCryptoService.java:108`<br>`src/main/java/com/camel/aggregator/service/PostQuantumCryptoService.java:117`<br>`src/main/java/com/camel/aggregator/service/PostQuantumCryptoService.java:122`<br>`src/main/java/com/camel/aggregator/service/PostQuantumCryptoService.java:124` |
| `ML-KEM-512` | kem | 512 | ML-KEM (FIPS 203) | First-Party Code (SAST/AST)<br>`src/main/java/com/camel/aggregator/service/PostQuantumCryptoService.java:116` |
| `ML-KEM-1024` | kem | 1024 | ML-KEM (FIPS 203) | First-Party Code (SAST/AST)<br>`src/main/java/com/camel/aggregator/service/PostQuantumCryptoService.java:118` |
| `ML-DSA-44` | signature | 44 | ML-DSA (FIPS 204) | First-Party Code (SAST/AST)<br>`src/main/java/com/camel/aggregator/service/PostQuantumCryptoService.java:119` |
| `ML-DSA-65` | signature | 65 | ML-DSA (FIPS 204) | First-Party Code (SAST/AST)<br>`src/main/java/com/camel/aggregator/service/PostQuantumCryptoService.java:120` |
| `ML-DSA-87` | signature | 87 | ML-DSA (FIPS 204) | First-Party Code (SAST/AST)<br>`src/main/java/com/camel/aggregator/service/PostQuantumCryptoService.java:121` |
| `bcpkix-jdk18on (Bouncy Castle Post-Quantum Primitives (ML-KEM / ML-DSA / SLH-DSA))` | kem | 768 / 65 | ML-KEM (FIPS 203) | Assimilated Upstream CBOM: Legion of the Bouncy Castle JCE & PQC Provider Specification (1.78+)<br>`Dependency: bcpkix-jdk18on@1.87` |
| `bcprov-jdk18on (Bouncy Castle Post-Quantum Primitives (ML-KEM / ML-DSA / SLH-DSA))` | kem | 768 / 65 | ML-KEM (FIPS 203) | Assimilated Upstream CBOM: Legion of the Bouncy Castle JCE & PQC Provider Specification (1.78+)<br>`Dependency: bcprov-jdk18on@1.87` |

### ⚠️ Quantum-Vulnerable Assets & Remediation Plan

| Component / Algorithm | Type / Primitive | Key Length / Curve | Recommended Target | Provenance / Context |
|---|---|---|---|---|
| **`key@e9291a5d-193f-443b-a8b1-437acaa4156c`**<br><sub>key@e9291a5d-193f-443b-a8b1-437acaa4156c</sub> | related-crypto-material / secret-key | Key | **ML-DSA-65 / SLH-DSA X.509 Certificate & KMS Key Rotation** | First-Party Code (SAST/AST)<br>`src/main/java/com/camel/aggregator/service/PostQuantumCryptoService.java` |
| **`key@5315c8bd-5141-43bd-ab66-80a0bf5c37fb`**<br><sub>key@5315c8bd-5141-43bd-ab66-80a0bf5c37fb</sub> | related-crypto-material / secret-key | Key | **ML-DSA-65 / SLH-DSA X.509 Certificate & KMS Key Rotation** | First-Party Code (SAST/AST)<br>`src/main/java/com/camel/aggregator/service/PostQuantumCryptoService.java` |
| **`ECDSA-P256`**<br><sub>ECDSA-P256</sub> | algorithm / signature | secp256r1 | **ML-DSA-65 / Dilithium (FIPS 204)** | First-Party Code (SAST/AST)<br>`src/main/resources/application-prod.yml:37`<br><sub><code>hybrid-tls-groups: X25519+MLKEM768,SecP256r1+MLKEM768</code></sub><br><br>`src/main/resources/application.yml:97`<br><sub><code>hybrid-tls-groups: X25519+MLKEM768,SecP256r1+MLKEM768</code></sub><br><br>`src/main/java/com/camel/aggregator/service/PostQuantumCryptoService.java:124`<br><sub><code>status.put("hybridTlsGroups", List.of("X25519+MLKEM768", "SecP256r1+MLKEM768"));</code></sub> |
| **`ECDH-X25519`**<br><sub>ECDH-X25519</sub> | algorithm / key-agreement | 25519 | **ML-KEM-768 / Kyber (FIPS 203)** | First-Party Code (SAST/AST)<br>`src/main/resources/application-prod.yml:37`<br><sub><code>hybrid-tls-groups: X25519+MLKEM768,SecP256r1+MLKEM768</code></sub><br><br>`src/main/resources/application.yml:97`<br><sub><code>hybrid-tls-groups: X25519+MLKEM768,SecP256r1+MLKEM768</code></sub><br><br>`src/main/java/com/camel/aggregator/service/PostQuantumCryptoService.java:122`<br><sub><code>"X25519+MLKEM768 (Hybrid TLS 1.3 Draft Group)"</code></sub><br><br>`src/main/java/com/camel/aggregator/service/PostQuantumCryptoService.java:124`<br><sub><code>status.put("hybridTlsGroups", List.of("X25519+MLKEM768", "SecP256r1+MLKEM768"));</code></sub> |
| **`bcpkix-jdk18on (Bouncy Castle Classical Asymmetric & PKIX Suite (RSA / ECDSA / Ed25519))`**<br><sub>RSA-2048 / ECDSA-P256 / Ed25519</sub> | signature / signature | 2048 / 256 | **Transition classical X.509 and CMS signatures to hybrid or pure ML-DSA-65** | Assimilated Upstream CBOM: Legion of the Bouncy Castle JCE & PQC Provider Specification (1.78+)<br>`Dependency: bcpkix-jdk18on@1.87` |
| **`bcprov-jdk18on (Bouncy Castle Classical Asymmetric & PKIX Suite (RSA / ECDSA / Ed25519))`**<br><sub>RSA-2048 / ECDSA-P256 / Ed25519</sub> | signature / signature | 2048 / 256 | **Transition classical X.509 and CMS signatures to hybrid or pure ML-DSA-65** | Assimilated Upstream CBOM: Legion of the Bouncy Castle JCE & PQC Provider Specification (1.78+)<br>`Dependency: bcprov-jdk18on@1.87` |

### 🔒 Classical Symmetric & Digest Assets

| Component Name | Primitive | Key Length | Quantum Resistance Assessment | Provenance / Location(s) |
|---|---|---|---|---|
| `SHA-256` | hash | 256 | Quantum-Resistant (Grover's proof) | First-Party Code (SAST/AST)<br>`src/main/java/com/camel/aggregator/config/DatabaseInitializer.java`<br>`Dockerfile:6`<br>`Dockerfile:46`<br>`Dockerfile:62`<br>`src/main/java/com/camel/aggregator/config/DatabaseInitializer.java:86`<br>`src/main/java/com/camel/aggregator/config/DatabaseInitializer.java:90` |
| `bcrypt` | kdf | 192 | Quantum-Resistant KDF / Password Hashing (Grover-resistant) | First-Party Code (SAST/AST)<br>`src/main/java/com/camel/aggregator/config/SecurityConfig.java:11`<br>`src/main/java/com/camel/aggregator/config/SecurityConfig.java:58` |
| `AES-192` | block-cipher | 192 | Review key length for Grover resistance | First-Party Code (SAST/AST)<br>`src/main/java/com/camel/aggregator/service/PostQuantumCryptoService.java:114` |
| `postgresql (JVM TLS 1.3 / JSSE / BoringSSL Client Transport)` | protocol | 256 | Quantum-Resistant (Grover's proof) | Assimilated Upstream CBOM: JVM TLS / Database / RPC Transport Security Profile<br>`Dependency: postgresql@42.7.15` |
| `httpclient5 (JVM TLS 1.3 / JSSE / BoringSSL Client Transport)` | protocol | 256 | Quantum-Resistant (Grover's proof) | Assimilated Upstream CBOM: JVM TLS / Database / RPC Transport Security Profile<br>`Dependency: httpclient5@5.7-beta1` |

### ⚠️ Unassimilated Third-Party Binaries & Cryptographic Blind Spots

> ℹ️ *The following third-party dependencies do not have verified upstream CBOM attestations in the catalog. They lower the audit confidence score until explicit CBOMs or attestations are published.* 

| Dependency Name | Version | Package URL (purl) | Status |
|---|---|---|---|
| `bucket4j-caffeine` | 8.10.1 | `pkg:maven/com.bucket4j/bucket4j-caffeine@8.10.1` | 🟡 Unassimilated (No upstream CBOM) |
| `bucket4j-redis` | 8.10.1 | `pkg:maven/com.bucket4j/bucket4j-redis@8.10.1` | 🟡 Unassimilated (No upstream CBOM) |
| `bucket4j-spring-boot-starter` | 0.14.0 | `pkg:maven/com.giffing.bucket4j.spring.boot.starter/bucket4j-spring-boot-starter@0.14.0` | 🟡 Unassimilated (No upstream CBOM) |
| `caffeine` | UNKNOWN | `pkg:maven/com.github.ben-manes.caffeine/caffeine` | 🟡 Unassimilated (No upstream CBOM) |
| `camel-graphql-starter` | 4.23.0 | `pkg:maven/org.apache.camel.springboot/camel-graphql-starter@4.23.0` | 🟡 Unassimilated (No upstream CBOM) |
| `camel-http-starter` | 4.23.0 | `pkg:maven/org.apache.camel.springboot/camel-http-starter@4.23.0` | 🟡 Unassimilated (No upstream CBOM) |
| `camel-jackson3-starter` | 4.23.0 | `pkg:maven/org.apache.camel.springboot/camel-jackson3-starter@4.23.0` | 🟡 Unassimilated (No upstream CBOM) |
| `camel-kafka-starter` | 4.23.0 | `pkg:maven/org.apache.camel.springboot/camel-kafka-starter@4.23.0` | 🟡 Unassimilated (No upstream CBOM) |
| `camel-openapi-java-starter` | 4.23.0 | `pkg:maven/org.apache.camel.springboot/camel-openapi-java-starter@4.23.0` | 🟡 Unassimilated (No upstream CBOM) |
| `camel-resilience4j-starter` | 4.23.0 | `pkg:maven/org.apache.camel.springboot/camel-resilience4j-starter@4.23.0` | 🟡 Unassimilated (No upstream CBOM) |
| `camel-rest-starter` | 4.23.0 | `pkg:maven/org.apache.camel.springboot/camel-rest-starter@4.23.0` | 🟡 Unassimilated (No upstream CBOM) |
| `camel-servlet-starter` | 4.23.0 | `pkg:maven/org.apache.camel.springboot/camel-servlet-starter@4.23.0` | 🟡 Unassimilated (No upstream CBOM) |
| `camel-spring-boot-starter` | 4.23.0 | `pkg:maven/org.apache.camel.springboot/camel-spring-boot-starter@4.23.0` | 🟡 Unassimilated (No upstream CBOM) |
| `camel-spring-redis-starter` | 4.23.0 | `pkg:maven/org.apache.camel.springboot/camel-spring-redis-starter@4.23.0` | 🟡 Unassimilated (No upstream CBOM) |
| `camel-test-spring-junit5` | 4.23.0 | `pkg:maven/org.apache.camel/camel-test-spring-junit5@4.23.0` | 🟡 Unassimilated (No upstream CBOM) |
| *... and 28 more unassimilated dependencies* | | | |

### ⚛️ Post-Quantum Cryptography (PQC) Modernization Roadmap

NIST finalized the principal post-quantum cryptography standards in August 2024: **FIPS 203** (ML-KEM), **FIPS 204** (ML-DSA), and **FIPS 205** (SLH-DSA). Below is the recommended migration path for replacing quantum-vulnerable public key algorithms and hardening symmetric ciphers against Grover's algorithm.

#### 🗺️ Cryptographic Algorithm Replacement Matrix

| Classical Primitive | Threat Mechanism | Post-Quantum Replacement | NIST Security Level | Migration Guidance |
|---|---|---|---|---|
| **RSA / Diffie-Hellman / ECDH / X25519** (Key Exchange / KEM) | Broken by Shor's algorithm | **ML-KEM-768 / ML-KEM-1024** (FIPS 203) or Hybrid **X25519MLKEM768** | Level 3 (AES-192 equiv) / Level 5 (AES-256 equiv) | Primary general-purpose key encapsulation. For TLS 1.3 and SSH, deploy hybrid `X25519MLKEM768` for seamless interoperability. |
| **RSA-PSS / ECDSA / Ed25519** (Digital Signatures) | Broken by Shor's algorithm | **ML-DSA-65 / ML-DSA-87** (FIPS 204) | Level 3 / Level 5 | Primary general-purpose lattice signatures for PKI, X.509 certs, code signing, and API tokens. |
| **High-Assurance Root / CA Signatures** | Broken by Shor's algorithm | **SLH-DSA** (FIPS 205 / SPHINCS+) | Level 1, 3, 5 | Stateless hash-based signatures with zero lattice assumptions; ideal for long-lived root trust stores. |
| **Firmware / Secure Boot Signing** | Broken by Shor's algorithm | **LMS / XMSS** (RFC 8554 / RFC 8391, NIST SP 800-208) | Level 3 / Level 5 | Stateful hash-based signatures with minimal memory/code overhead; optimal for microcontrollers. |
| **AES-128 (Symmetric Encryption)** | Halved by Grover's (effective 64-bit security) | **AES-256-GCM** or **ChaCha20-Poly1305** | Level 5 (effective 128-bit quantum security) | Upgrade symmetric key lengths from 128-bit to 256-bit to preserve Grover resistance. |
| **SHA-1 / MD5 (Hash Functions)** | Broken classical collisions + quantum Grover | **SHA-256 / SHA-384 / SHA-512 / SHA-3-256** | Level 3 - 5 | Deprecate weak digests immediately. Use SHA-256 or SHA-3-256 as quantum-safe baseline. |

#### 💻 Multi-Language PQC Implementation Recipes

<details>
<summary><b>Swift (iOS, macOS, Server-side Swift)</b></summary>

```swift
import CryptoKit
// 1. Symmetric Grover resistance (use 256-bit keys)
let symmetricKey = SymmetricKey(size: .bits256)
let sealedBox = try AES.GCM.seal(data, using: symmetricKey)

// 2. Post-Quantum KEM via SwiftCrypto / liboqs-swift:
#if canImport(OQS)
import OQS
let kem = OQSKEM(algorithm: .mlkem768)
let (publicKey, secretKey) = try kem.generateKeyPair()
let (ciphertext, sharedSecretSender) = try kem.encapsulate(publicKey: publicKey)
let sharedSecretReceiver = try kem.decapsulate(ciphertext: ciphertext, secretKey: secretKey)
#endif
```
</details>

<details>
<summary><b>Go (Go 1.24+ crypto/mlkem & Hybrid TLS)</b></summary>

```go
package main

import (
    "crypto/mlkem" // Standard library in Go 1.24+
    "crypto/tls"
)

func main() {
    // 1. FIPS 203 ML-KEM-768 Key Encapsulation
    decapsKey, _ := mlkem.GenerateKey768()
    encapsKey := decapsKey.EncapsulationKey()
    ciphertext, sharedSecretClient := encapsKey.Encapsulate()
    sharedSecretServer, _ := decapsKey.Decapsulate(ciphertext)
    _ = sharedSecretServer

    // 2. Hybrid Post-Quantum TLS 1.3 Client
    tlsConfig := &tls.Config{
        MinVersion:       tls.VersionTLS13,
        CurvePreferences: []tls.CurveID{tls.X25519MLKEM768, tls.X25519},
    }
    _ = tlsConfig
}
```
</details>

<details>
<summary><b>Python (cryptography 44.0+ & liboqs-python)</b></summary>

```python
from cryptography.hazmat.primitives.ciphers.aead import AESGCM

# 1. Grover-resistant 256-bit symmetric AEAD
key = AESGCM.generate_key(bit_length=256)
aesgcm = AESGCM(key)

# 2. FIPS 203 ML-KEM-768 via liboqs-python
import oqs
with oqs.KeyEncapsulation('ML-KEM-768') as kem:
    public_key = kem.generate_keypair()
    ciphertext, shared_secret_sender = kem.encap_secret(public_key)
    shared_secret_receiver = kem.decap_secret(ciphertext)
    assert shared_secret_sender == shared_secret_receiver
```
</details>

<details>
<summary><b>Rust (pqcrypto / aws-lc-rs)</b></summary>

```rust
use pqcrypto_kyber::kyber768; // FIPS 203 ML-KEM-768
use pqcrypto_traits::kem::{PublicKey, SecretKey, SharedSecret};

fn main() {
    let (pk, sk) = kyber768::keypair();
    let (ss_sender, ct) = kyber768::encapsulate(&pk);
    let ss_receiver = kyber768::decapsulate(&ct, &sk);
    assert_eq!(ss_sender.as_bytes(), ss_receiver.as_bytes());
}
```
</details>

<details>
<summary><b>Java / Kotlin (Bouncy Castle 1.78+)</b></summary>

```java
import org.bouncycastle.pqc.jcajce.provider.BouncyCastlePQCProvider;
import org.bouncycastle.pqc.jcajce.spec.MLKEMParameterSpec;
import java.security.*;

Security.addProvider(new BouncyCastlePQCProvider());
KeyPairGenerator kpg = KeyPairGenerator.getInstance("ML-KEM", "BCPQC");
kpg.initialize(MLKEMParameterSpec.ml_kem_768);
KeyPair kp = kpg.generateKeyPair();
```
</details>

<details>
<summary><b>TypeScript / Node.js</b></summary>

```typescript
import { mlkem768 } from '@noble/post-quantum/ml-kem';

const [aliceKeys, alicePub] = mlkem768.keygen();
const [ciphertext, sharedBob] = mlkem768.encapsulate(alicePub);
const sharedAlice = mlkem768.decapsulate(ciphertext, aliceKeys);
```
</details>

### 🌐 Open Source CBOM Intelligence & Supply Chain Attestation Locators

Third-party dependencies account for the vast majority of cryptographic attack surfaces. When upstream packages do not ship with explicit CBOM files, use the following sources and methods to uncover cryptographic metadata:

1. **OCI 1.1 / Sigstore Cosign Attestations (`application/vnd.cyclonedx+json`)**:
   - Many open-source container images and libraries attach CycloneDX CBOM attestations via Sigstore Cosign.
   - Query attestations using Cosign:
     ```bash
     cosign download attestation --predicate-type https://cyclonedx.org/bom ghcr.io/<org>/<image>:<tag> | jq -r .payload | base64 -d | jq .
     ```
2. **OpenSSF Security Insights (`SECURITY-INSIGHTS.yml`)**:
   - Repositories implementing OpenSSF Security Insights declare encryption standards and key management under `/.github/SECURITY-INSIGHTS.yml`.
3. **Package Registry Provenance & Hash Attestations**:
   - **PyPI (PEP 740)**: Inspect cryptographic provenance via `https://pypi.org/pypi/<package>/json`.
   - **npm Provenance**: Verify build provenance and sign-offs with `npm view <package> --json`.
   - **Swift Package Index**: Discover cryptography framework dependencies directly from SwiftPM manifests and DocC documentation.
4. **Direct Assimilation with `--external-cbom`**:
   - Ingest any vendor or upstream CycloneDX CBOM file directly into `jsi-bom-actions`:
     ```bash
     python scripts/analyze_cbom.py build/cbom.cyclonedx.json --sbom build/sbom.cyclonedx.json --external-cbom vendor.cbom.json
     ```
   - This directly credits verified dependencies and elevates the repository's **Audit Confidence Score**.
