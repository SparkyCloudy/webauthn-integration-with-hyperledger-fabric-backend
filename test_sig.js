const crypto = require('crypto');

function bufToHex(buffer) {
  return Array.prototype.map.call(new Uint8Array(buffer), x => ('00' + x.toString(16)).slice(-2)).join('');
}

function concat(...arrays) {
  let totalLength = 0;
  for (const arr of arrays) totalLength += arr.length;
  const result = new Uint8Array(totalLength);
  let offset = 0;
  for (const arr of arrays) {
    result.set(arr, offset);
    offset += arr.length;
  }
  return result;
}

function derLength(len) {
  if (len < 128) return [len];
  const bytes = [];
  let temp = len;
  while (temp > 0) {
    bytes.unshift(temp & 0xFF);
    temp >>= 8;
  }
  return [0x80 | bytes.length, ...bytes];
}

function tlv(type, content) {
  const bytes = new Uint8Array(content);
  const lenBytes = derLength(bytes.length);
  const res = new Uint8Array(1 + lenBytes.length + bytes.length);
  res[0] = type;
  res.set(lenBytes, 1);
  res.set(bytes, 1 + lenBytes.length);
  return res;
}

function rawSignatureToDer(rawSig) {
  const r = new Uint8Array(rawSig.slice(0, 32));
  let s = new Uint8Array(rawSig.slice(32, 64));

  // secp256r1 curve order N
  const N = BigInt("0xFFFFFFFF00000000FFFFFFFFFFFFFFFFBCE6FAADA7179E84F3B9CAC2FC632551");
  const halfN = N / 2n;

  // Convert s to BigInt to check if it is low-S
  const sHex = bufToHex(s);
  let sVal = BigInt("0x" + sHex);

  console.log("Original sVal:", sVal.toString(16));
  console.log("halfN:        ", halfN.toString(16));

  if (sVal > halfN) {
    console.log("sVal is high-S, normalising to low-S...");
    sVal = N - sVal;
    console.log("Normalised sVal:", sVal.toString(16));
    // Convert sVal back to 32-byte big-endian Uint8Array
    let newSHex = sVal.toString(16);
    if (newSHex.length % 2 !== 0) newSHex = '0' + newSHex;
    const newS = new Uint8Array(32);
    const sBuf = new Uint8Array(newSHex.match(/.{1,2}/g).map(byte => parseInt(byte, 16)));
    newS.set(sBuf, 32 - sBuf.length);
    s = newS;
  } else {
    console.log("sVal is already low-S.");
  }

  function encodeInteger(bytes) {
    let start = 0;
    while (start < bytes.length - 1 && bytes[start] === 0) {
      start++;
    }
    let content = bytes.slice(start);
    if ((content[0] & 0x80) !== 0) {
      const padded = new Uint8Array(content.length + 1);
      padded.set(content, 1);
      content = padded;
    }
    return tlv(0x02, content);
  }

  const rDer = encodeInteger(r);
  const sDer = encodeInteger(s);
  return tlv(0x30, concat(rDer, sDer));
}

async function runTest() {
  console.log("Generating key pair...");
  const keyPair = await crypto.subtle.generateKey(
    { name: "ECDSA", namedCurve: "P-256" },
    true,
    ["sign", "verify"]
  );

  let verified = false;
  let attempts = 0;
  
  // Keep signing different data until we get a high-S signature
  while (attempts < 100) {
    attempts++;
    const message = new TextEncoder().encode("Hello, Hyperledger Fabric! Attempt: " + attempts);
    const sigBuf = await crypto.subtle.sign(
      { name: "ECDSA", hash: { name: "SHA-256" } },
      keyPair.privateKey,
      message
    );

    const rawSig = new Uint8Array(sigBuf);
    const s = rawSig.slice(32, 64);
    const N = BigInt("0xFFFFFFFF00000000FFFFFFFFFFFFFFFFBCE6FAADA7179E84F3B9CAC2FC632551");
    const halfN = N / 2n;
    const sVal = BigInt("0x" + bufToHex(s));

    if (sVal > halfN) {
      console.log(`Found high-S signature after ${attempts} attempts!`);
      const sigDer = rawSignatureToDer(rawSig);

      // Export public key
      const spkiBuf = await crypto.subtle.exportKey("spki", keyPair.publicKey);
      const publicKeyObject = crypto.createPublicKey({
        key: Buffer.from(spkiBuf),
        format: "der",
        type: "spki"
      });

      console.log("Verifying normalized signature...");
      verified = crypto.verify(
        "sha256",
        message,
        publicKeyObject,
        Buffer.from(sigDer)
      );
      break;
    }
  }

  console.log("Verification Result:", verified ? "SUCCESS" : "FAILED");
}

runTest().catch(console.error);
