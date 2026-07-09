package main

import (
	"crypto/ecdsa"
	"crypto/sha256"
	"crypto/x509"
	"encoding/asn1"
	"encoding/pem"
	"fmt"
	"io/ioutil"
	"math/big"
)

type ECDSASignature struct {
	R, S *big.Int
}

func main() {
	// 1. Load certificate
	certBytes, err := ioutil.ReadFile("debug_keys/certificate.pem")
	if err != nil {
		fmt.Printf("Error reading certificate.pem: %v\n", err)
		return
	}
	
	block, _ := pem.Decode(certBytes)
	if block == nil {
		fmt.Println("Failed to parse PEM block from certificate")
		return
	}

	var pubKey *ecdsa.PublicKey
	if block.Type == "CERTIFICATE" {
		cert, err := x509.ParseCertificate(block.Bytes)
		if err != nil {
			fmt.Printf("Failed to parse certificate: %v\n", err)
			return
		}
		var ok bool
		pubKey, ok = cert.PublicKey.(*ecdsa.PublicKey)
		if !ok {
			fmt.Println("Certificate public key is not ECDSA")
			return
		}
	} else {
		fmt.Printf("PEM block type is not CERTIFICATE: %s\n", block.Type)
		return
	}

	// 2. Load proposal bytes
	proposalBytes, err := ioutil.ReadFile("debug_keys/proposal.bin")
	if err != nil {
		fmt.Printf("Error reading proposal.bin: %v\n", err)
		return
	}

	// 3. Load signature bytes
	sigBytes, err := ioutil.ReadFile("debug_keys/signature.bin")
	if err != nil {
		fmt.Printf("Error reading signature.bin: %v\n", err)
		return
	}

	// 4. Compute SHA-256 digest
	digest := sha256.Sum256(proposalBytes)
	fmt.Printf("Go computed digest: %x\n", digest)

	// 5. Unmarshal DER signature
	var sig ECDSASignature
	_, err = asn1.Unmarshal(sigBytes, &sig)
	if err != nil {
		fmt.Printf("Failed to unmarshal DER signature: %v\n", err)
		return
	}

	// 6. Verify signature
	valid := ecdsa.Verify(pubKey, digest[:], sig.R, sig.S)
	fmt.Printf("Go ecdsa.Verify Result: %t\n", valid)
}
