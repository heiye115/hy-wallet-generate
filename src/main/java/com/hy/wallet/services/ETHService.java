package com.hy.wallet.services;

import org.bitcoinj.crypto.ChildNumber;
import org.bitcoinj.crypto.DeterministicKey;
import org.bitcoinj.crypto.HDKeyDerivation;
import org.web3j.crypto.ECKeyPair;
import org.web3j.crypto.Keys;
import com.hy.wallet.utils.EthChecksum;

import java.math.BigInteger;

/**
 * ETH service.
 * Derives a secp256k1 private key using the BIP44 path m/44'/60'/0'/0/0 and
 * computes a standard Ethereum address.
 */
public class ETHService {

    /**
     * ETH address and private key pair.
     *
     * @param address    address (0x-prefixed)
     * @param privateHex private key (hex, 0x-prefixed)
     */
    public record EthPair(String address, String privateHex) {
    }

    /**
     * Generate an ETH address and private key.
     *
     * @param seedBytes BIP32 seed
     * @param index address index
     * @return address and private key
     */
    public static EthPair generateEth(byte[] seedBytes, int index) {
        // BIP32 derivation via bitcoinj to obtain the final private key
        DeterministicKey root = HDKeyDerivation.createMasterPrivateKey(seedBytes);
        DeterministicKey purpose44 = HDKeyDerivation.deriveChildKey(root, new ChildNumber(44, true));
        DeterministicKey coinType60 = HDKeyDerivation.deriveChildKey(purpose44, new ChildNumber(60, true));
        DeterministicKey account0 = HDKeyDerivation.deriveChildKey(coinType60, new ChildNumber(0, true));
        DeterministicKey change0 = HDKeyDerivation.deriveChildKey(account0, new ChildNumber(0, false));
        DeterministicKey indexKey = HDKeyDerivation.deriveChildKey(change0, new ChildNumber(index, false));

        BigInteger priv = new BigInteger(1, indexKey.getPrivKeyBytes());
        ECKeyPair ecKeyPair = ECKeyPair.create(priv);
        // get the address via web3j (lowercase, no checksum), then convert to EIP-55 checksum address
        String lower = Keys.getAddress(ecKeyPair.getPublicKey());
        String address = EthChecksum.toChecksumAddress(lower);
        // private key output as 0x-prefixed 64-char lowercase hex (left-padded with zeros)
        String privateHexNoPrefix = leftPad64(priv.toString(16));
        String privateHex = "0x" + privateHexNoPrefix;
        return new EthPair(address, privateHex);
    }

    /**
     * Left-pad the hex string to 64 chars.
     */
    private static String leftPad64(String hex) {
        String lower = hex.toLowerCase();
        return "0".repeat(Math.max(0, 64 - lower.length())) + lower;
    }
}
