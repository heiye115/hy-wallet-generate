package com.hy.wallet.services;

import com.hy.wallet.i18n.Language;
import com.hy.wallet.i18n.Messages;
import org.bitcoinj.base.Base58;
import org.bitcoinj.crypto.ChildNumber;
import org.bitcoinj.crypto.DeterministicKey;
import org.bitcoinj.crypto.HDKeyDerivation;
import org.bouncycastle.crypto.digests.KeccakDigest;

import java.math.BigInteger;
import java.util.Arrays;

/**
 * TRON service.
 * Derives a secp256k1 private key using the BIP44 path m/44'/195'/0'/0/0 and
 * computes the TRON address (Base58Check).
 * TRON address generation flow:
 * 1) Keccak-256 over the public key (uncompressed, 0x04 prefix removed), take the last 20 bytes
 * 2) Prepend 0x41 (mainnet) -> 21-byte address
 * 3) Double SHA-256 over the address above, take the first 4 bytes as checksum
 * 4) Base58 encode address + checksum
 */
public class TronService {

    /**
     * TRON address and private key pair.
     *
     * @param address    Base58 address
     * @param privateHex private key in hex (0x-prefixed)
     */
    public record TronPair(String address, String privateHex) {
    }

    /**
     * Generate a TRON address and private key (Simplified Chinese exception
     * messages by default).
     *
     * @param seedBytes BIP32 seed
     * @param index address index
     * @return address and private key
     */
    public static TronPair generateTron(byte[] seedBytes, int index) {
        return generateTron(seedBytes, index, Language.ZH_CN);
    }

    /**
     * Generate a TRON address and private key.
     *
     * @param seedBytes BIP32 seed
     * @param index address index
     * @param lang exception message language
     * @return address and private key
     */
    public static TronPair generateTron(byte[] seedBytes, int index, Language lang) {
        // m/44'/195'/0'/0/index
        DeterministicKey root = HDKeyDerivation.createMasterPrivateKey(seedBytes);
        DeterministicKey purpose44 = HDKeyDerivation.deriveChildKey(root, new ChildNumber(44, true));
        DeterministicKey coinType195 = HDKeyDerivation.deriveChildKey(purpose44, new ChildNumber(195, true));
        DeterministicKey account0 = HDKeyDerivation.deriveChildKey(coinType195, new ChildNumber(0, true));
        DeterministicKey change0 = HDKeyDerivation.deriveChildKey(account0, new ChildNumber(0, false));
        DeterministicKey indexKey = HDKeyDerivation.deriveChildKey(change0, new ChildNumber(index, false));

        BigInteger priv = new BigInteger(1, indexKey.getPrivKeyBytes());
        // compute the uncompressed public key
        byte[] uncompressedPubKey = indexKey.getPubKeyPoint().getEncoded(false); // 65 bytes, first byte 0x04
        byte[] pubKeyNoPrefix = Arrays.copyOfRange(uncompressedPubKey, 1, uncompressedPubKey.length);

        // keccak-256
        byte[] keccak = keccak256(pubKeyNoPrefix);
        byte[] last20 = Arrays.copyOfRange(keccak, keccak.length - 20, keccak.length);

        // TRON prefix 0x41
        byte[] tronAddr = new byte[last20.length + 1];
        tronAddr[0] = 0x41;
        System.arraycopy(last20, 0, tronAddr, 1, last20.length);

        // Base58Check (double SHA-256, take the first 4 bytes as checksum)
        byte[] checksum = doubleSha256(tronAddr, lang);
        byte[] addrWithChecksum = new byte[tronAddr.length + 4];
        System.arraycopy(tronAddr, 0, addrWithChecksum, 0, tronAddr.length);
        System.arraycopy(checksum, 0, addrWithChecksum, tronAddr.length, 4);
        String base58Addr = Base58.encode(addrWithChecksum);

        // private key output as 0x-prefixed 64-char lowercase hex (left-padded with zeros)
        String privateHex = "0x" + leftPad64(priv.toString(16));
        return new TronPair(base58Addr, privateHex);
    }

    /**
     * Compute Keccak-256.
     *
     * @param input input data
     * @return hash output
     */
    private static byte[] keccak256(byte[] input) {
        KeccakDigest keccak = new KeccakDigest(256);
        keccak.update(input, 0, input.length);
        byte[] out = new byte[32];
        keccak.doFinal(out, 0);
        return out;
    }

    /**
     * Apply double SHA-256 to the input data and return the first 4 bytes as checksum.
     *
     * @param input input data
     * @param lang exception message language
     * @return checksum (first 4 bytes)
     */
    private static byte[] doubleSha256(byte[] input, Language lang) {
        try {
            java.security.MessageDigest md = java.security.MessageDigest.getInstance("SHA-256");
            byte[] first = md.digest(input);
            byte[] second = md.digest(first);
            return Arrays.copyOfRange(second, 0, 4);
        } catch (Exception e) {
            throw new RuntimeException(Messages.get(Messages.ERR_TRON_SHA256, lang), e);
        }
    }

    /**
     * Left-pad the hex string to 64 chars.
     */
    private static String leftPad64(String hex) {
        String lower = hex.toLowerCase();
        return "0".repeat(Math.max(0, 64 - lower.length())) + lower;
    }
}
