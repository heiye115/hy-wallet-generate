package com.hy.wallet.utils;

import org.bouncycastle.crypto.digests.KeccakDigest;

import java.util.Arrays;
import java.util.HexFormat;

/**
 * Ethereum EIP-55 checksum address utility.
 * Reference spec: https://eips.ethereum.org/EIPS/eip-55
 * Takes a lowercase address (without the 0x prefix) and outputs a mixed-case
 * checksum address (with 0x).
 */
public class EthChecksum {

    /**
     * Generate a checksum address according to EIP-55.
     * @param lowerNoPrefix lowercase address (without 0x), length 40
     * @return checksum address with 0x prefix
     */
    public static String toChecksumAddress(String lowerNoPrefix) {
        String lower = lowerNoPrefix.toLowerCase();
        byte[] hash = keccak256(lower.getBytes());
        StringBuilder sb = new StringBuilder("0x");
        for (int i = 0; i < lower.length(); i++) {
            char c = lower.charAt(i);
            int hashNibble = (hash[i / 2] >> ((i % 2 == 0) ? 4 : 0)) & 0x0F; // take the corresponding nibble
            if (Character.isDigit(c)) {
                sb.append(c);
            } else {
                sb.append((hashNibble >= 8) ? Character.toUpperCase(c) : c);
            }
        }
        return sb.toString();
    }

    /**
     * Derive an EIP-55 address from a 65-byte uncompressed secp256k1 public key
     * (`0x04 || X || Y`), matching Keccak-256("X || Y")'s last 20 bytes.
     * @param uncompressedPublicKey uncompressed public key
     * @return checksum address with 0x
     */
    public static String addressFromUncompressedPublicKey(byte[] uncompressedPublicKey) {
        if (uncompressedPublicKey == null
                || uncompressedPublicKey.length != 65
                || uncompressedPublicKey[0] != 0x04) {
            throw new IllegalArgumentException("Expected an uncompressed 65-byte public key");
        }
        byte[] publicCoordinates = Arrays.copyOfRange(uncompressedPublicKey, 1, uncompressedPublicKey.length);
        byte[] hash = keccak256(publicCoordinates);
        String lowerNoPrefix = HexFormat.of().formatHex(hash, 12, 32);
        return toChecksumAddress(lowerNoPrefix);
    }

    /**
     * Validate whether the address is a valid EIP-55 checksum address.
     * @param address input address (must start with 0x)
     * @return true = validation passed
     */
    public static boolean isValidChecksumAddress(String address) {
        if (address == null || !address.startsWith("0x") || address.length() != 42) return false;
        String hex = address.substring(2);
        if (!hex.matches("[0-9a-fA-F]{40}")) return false;
        String lower = hex.toLowerCase();
        String checksummed = toChecksumAddress(lower).substring(2);
        return address.substring(2).equals(checksummed);
    }

    /** Keccak-256 */
    private static byte[] keccak256(byte[] input) {
        KeccakDigest k = new KeccakDigest(256);
        k.update(input, 0, input.length);
        byte[] out = new byte[32];
        k.doFinal(out, 0);
        return out;
    }
}
