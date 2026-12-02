package com.hy.wallet.services;

import org.bitcoinj.base.LegacyAddress;
import org.bitcoinj.base.SegwitAddress;
import org.bitcoinj.core.NetworkParameters;
import org.bitcoinj.crypto.ChildNumber;
import org.bitcoinj.crypto.DeterministicKey;
import org.bitcoinj.crypto.ECKey;
import org.bitcoinj.crypto.HDKeyDerivation;
import org.bitcoinj.params.MainNetParams;
// WIF is output via ECKey's built-in method, no dependency on the DumpedPrivateKey class

/**
 * BTC service.
 * Generates the following via BIP32/BIP44 derivation paths:
 * - Legacy (P2PKH) address: m/44'/0'/0'/0/0
 * - Native SegWit (P2WPKH/Bech32) address: m/84'/0'/0'/0/0
 */
public class BTCService {

    /**
     * Encapsulates a BTC address and its WIF private key.
     * @param address address
     * @param wif private key in WIF format
     */
    public record BtcPair(String address, String wif) {}

    private static final NetworkParameters MAIN = MainNetParams.get();

    /**
     * Generate a Legacy (P2PKH) address and private key (WIF).
     * @param seedBytes BIP32 seed bytes
     * @param index address index
     * @return address and WIF private key
     */
    public static BtcPair generateLegacy(byte[] seedBytes, int index) {
        // m/44'/0'/0'/0/index
        DeterministicKey root = HDKeyDerivation.createMasterPrivateKey(seedBytes);
        DeterministicKey purpose44 = HDKeyDerivation.deriveChildKey(root, new ChildNumber(44, true));
        DeterministicKey coinType0 = HDKeyDerivation.deriveChildKey(purpose44, new ChildNumber(0, true));
        DeterministicKey account0 = HDKeyDerivation.deriveChildKey(coinType0, new ChildNumber(0, true));
        DeterministicKey change0 = HDKeyDerivation.deriveChildKey(account0, new ChildNumber(0, false));
        DeterministicKey indexKey = HDKeyDerivation.deriveChildKey(change0, new ChildNumber(index, false));

        ECKey ecKey = ECKey.fromPrivate(indexKey.getPrivKeyBytes());
        String address = LegacyAddress.fromKey(MAIN, ecKey).toString();
        String wif = ecKey.getPrivateKeyAsWiF(MAIN);
        return new BtcPair(address, wif);
    }

    /**
     * Generate a Native SegWit (Bech32/P2WPKH) address and private key (WIF).
     * @param seedBytes BIP32 seed bytes
     * @param index address index
     * @return address and WIF private key
     */
    public static BtcPair generateSegwit(byte[] seedBytes, int index) {
        // m/84'/0'/0'/0/index
        DeterministicKey root = HDKeyDerivation.createMasterPrivateKey(seedBytes);
        DeterministicKey purpose84 = HDKeyDerivation.deriveChildKey(root, new ChildNumber(84, true));
        DeterministicKey coinType0 = HDKeyDerivation.deriveChildKey(purpose84, new ChildNumber(0, true));
        DeterministicKey account0 = HDKeyDerivation.deriveChildKey(coinType0, new ChildNumber(0, true));
        DeterministicKey change0 = HDKeyDerivation.deriveChildKey(account0, new ChildNumber(0, false));
        DeterministicKey indexKey = HDKeyDerivation.deriveChildKey(change0, new ChildNumber(index, false));

        ECKey ecKey = ECKey.fromPrivate(indexKey.getPrivKeyBytes());
        String address = SegwitAddress.fromKey(MAIN, ecKey).toString();
        String wif = ecKey.getPrivateKeyAsWiF(MAIN);
        return new BtcPair(address, wif);
    }
}
