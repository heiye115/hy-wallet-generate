package com.hy.wallet.services;

import com.hy.wallet.utils.Slip10Ed25519;
import org.bitcoinj.base.Base58;
import org.bouncycastle.crypto.params.Ed25519PrivateKeyParameters;
import org.bouncycastle.crypto.params.Ed25519PublicKeyParameters;

import java.util.Arrays;

/**
 * Solana service.
 * Generates a keypair using SLIP-0010 Ed25519 hardened derivation, path m/44'/501'/0'/0'.
 * The address is the Base58 representation of the Ed25519 public key; the private key is
 * output in Base58 format (64-byte secret key, including the public key part).
 */
public class SolanaService {

    /**
     * Solana address and private key pair.
     *
     * @param address        Base58 address (public key)
     * @param privateEncoded Base58-encoded 64-byte private key (secret key)
     */
    public record SolPair(String address, String privateEncoded) {
    }

    /**
     * Generate a Solana address and private key.
     *
     * @param seedBytes BIP32 seed
     * @param index account index (m/44'/501'/index'/0')
     * @return address and private key
     */
    public static SolPair generateSol(byte[] seedBytes, int index) {
        // path: m/44'/501'/index'/0'
        Slip10Ed25519.Node master = Slip10Ed25519.master(seedBytes);
        Slip10Ed25519.Node m44 = Slip10Ed25519.deriveHardened(master, 44);
        Slip10Ed25519.Node c501 = Slip10Ed25519.deriveHardened(m44, 501);
        Slip10Ed25519.Node acc = Slip10Ed25519.deriveHardened(c501, index);
        Slip10Ed25519.Node change0 = Slip10Ed25519.deriveHardened(acc, 0);

        byte[] privKey32 = change0.getKey();
        Ed25519PrivateKeyParameters priv = new Ed25519PrivateKeyParameters(privKey32, 0);
        Ed25519PublicKeyParameters pub = priv.generatePublicKey();

        byte[] pubBytes = pub.getEncoded();
        String address = Base58.encode(pubBytes);

        // Solana commonly exports private keys as 64 bytes (32 priv + 32 pub);
        // output Base58 in this format for compatibility with common tools
        byte[] secret64 = new byte[64];
        System.arraycopy(privKey32, 0, secret64, 0, 32);
        System.arraycopy(pubBytes, 0, secret64, 32, 32);

        String privateBase58 = Base58.encode(secret64);
        return new SolPair(address, privateBase58);
    }
}
