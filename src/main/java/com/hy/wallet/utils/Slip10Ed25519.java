package com.hy.wallet.utils;

import org.bouncycastle.crypto.digests.SHA512Digest;
import org.bouncycastle.crypto.macs.HMac;
import org.bouncycastle.crypto.params.KeyParameter;

import java.nio.ByteBuffer;

/**
 * SLIP-0010 Ed25519 hardened derivation utility.
 * Reference spec: https://github.com/satoshilabs/slips/blob/master/slip-0010.md
 * Supports hardened derivation only (Ed25519 defines hardened derivation only),
 * used for BIP44 paths of Ed25519 chains such as Solana.
 */
public class Slip10Ed25519 {

    /** Constant: HMAC-SHA512 seed key */
    private static final byte[] ED25519_SEED_KEY = "ed25519 seed".getBytes();

    /**
     * Node structure: contains the derived private key (left 32 bytes) and
     * chain code (right 32 bytes).
     */
    public static class Node {
        private final byte[] key; // left 32 bytes, used as private key material
        private final byte[] chainCode; // right 32 bytes

        public Node(byte[] key, byte[] chainCode) {
            this.key = key;
            this.chainCode = chainCode;
        }

        /** Get the private key material (32 bytes) */
        public byte[] getKey() {
            return key;
        }

        /** Get the chain code (32 bytes) */
        public byte[] getChainCode() {
            return chainCode;
        }
    }

    /**
     * Generate the master node.
     *
     * @param seed BIP32 seed bytes
     * @return master node
     */
    public static Node master(byte[] seed) {
        byte[] out = hmacSha512(ED25519_SEED_KEY, seed);
        byte[] key = new byte[32];
        byte[] chainCode = new byte[32];
        System.arraycopy(out, 0, key, 0, 32);
        System.arraycopy(out, 32, chainCode, 0, 32);
        return new Node(key, chainCode);
    }

    /**
     * Derive a hardened child node: index'
     *
     * @param parent parent node
     * @param index  child index (without the hardened bit)
     * @return child node
     */
    public static Node deriveHardened(Node parent, int index) {
        // input data: 0x00 || key || index_with_hardened
        int hardenedIndex = index | 0x8000_0000; // set the highest bit
        ByteBuffer bb = ByteBuffer.allocate(1 + 32 + 4);
        bb.put((byte) 0x00);
        bb.put(parent.key);
        bb.putInt(hardenedIndex);

        byte[] out = hmacSha512(parent.chainCode, bb.array());
        byte[] key = new byte[32];
        byte[] chainCode = new byte[32];
        System.arraycopy(out, 0, key, 0, 32);
        System.arraycopy(out, 32, chainCode, 0, 32);
        return new Node(key, chainCode);
    }

    /**
     * Compute HMAC-SHA512.
     *
     * @param key  key bytes
     * @param data data
     * @return 64-byte output
     */
    private static byte[] hmacSha512(byte[] key, byte[] data) {
        HMac hmac = new HMac(new SHA512Digest());
        hmac.init(new KeyParameter(key));
        hmac.update(data, 0, data.length);
        byte[] out = new byte[64];
        hmac.doFinal(out, 0);
        return out;
    }
}
