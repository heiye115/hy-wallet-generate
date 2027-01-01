package com.hy.wallet.core;

import com.hy.wallet.i18n.Language;
import com.hy.wallet.i18n.Messages;
import com.hy.wallet.model.Chain;
import com.hy.wallet.model.WalletInfo;
import com.hy.wallet.services.BTCService;
import com.hy.wallet.services.ETHService;
import com.hy.wallet.services.SolanaService;
import com.hy.wallet.services.TronService;
import com.hy.wallet.utils.CryptoUtils;
import org.bitcoinj.crypto.MnemonicCode;
import org.bitcoinj.wallet.DeterministicSeed;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Core wallet generation class.
 * Responsibilities:
 * 1. Generate 128-bit entropy with SecureRandom and produce a 12-word BIP39 mnemonic
 * 2. Derive the BIP32 seed from the mnemonic
 * 3. Call each chain service to generate addresses and private keys
 */
public class WalletGenerator {
    private static final Logger log = LoggerFactory.getLogger(WalletGenerator.class);

    /**
     * Generate a single wallet (Simplified Chinese exception messages by default).
     * @return the packaged wallet information
     */
    public WalletInfo generateOne() {
        return generateOne(Language.ZH_CN);
    }

    /**
     * Generate a single wallet.
     * @param lang exception message language
     * @return the packaged wallet information
     */
    public WalletInfo generateOne(Language lang) {
        return generateOne(lang, Chain.all());
    }

    /**
     * Generate a single wallet, deriving only requested chains.
     * @param lang exception message language
     * @param requestedChains chains to derive
     * @return the packaged wallet information
     */
    public WalletInfo generateOne(Language lang, Set<Chain> requestedChains) {
        try {
            // 1) generate 128-bit entropy (12 words)
            byte[] entropy = new byte[16];
            SecureRandom sr = CryptoUtils.secureRandom();
            sr.nextBytes(entropy);

            // 2) BIP39 mnemonic
            List<String> mnemonic = MnemonicCode.INSTANCE.toMnemonic(entropy);

            // 3) BIP32 seed (empty passphrase)
            DeterministicSeed seed = new DeterministicSeed(mnemonic, null, "", 0L);
            byte[] seedBytes = seed.getSeedBytes();

            // 4) generate addresses and private keys for selected chains (default index=0)
            WalletInfo info = new WalletInfo();
            info.setMnemonic(mnemonic);
            Set<Chain> chains = new LinkedHashSet<>(Chain.resolve(requestedChains));

            if (chains.remove(Chain.BTC_LEGACY)) {
                BTCService.BtcPair legacy = BTCService.generateLegacy(seedBytes, 0);
                info.setBtcLegacyAddress(legacy.address());
                info.setBtcLegacyWif(legacy.wif());
            }
            if (chains.remove(Chain.BTC_SEGWIT)) {
                BTCService.BtcPair segwit = BTCService.generateSegwit(seedBytes, 0);
                info.setBtcSegwitAddress(segwit.address());
                info.setBtcSegwitWif(segwit.wif());
            }
            if (chains.remove(Chain.ETH)) {
                ETHService.EthPair ethPair = ETHService.generateEth(seedBytes, 0);
                info.setEthAddress(ethPair.address());
                info.setEthPrivateHex(ethPair.privateHex());
            }
            if (chains.remove(Chain.SOL)) {
                SolanaService.SolPair solPair = SolanaService.generateSol(seedBytes, 0);
                info.setSolAddress(solPair.address());
                info.setSolPrivate(solPair.privateEncoded());
            }
            if (chains.remove(Chain.TRON)) {
                TronService.TronPair tronPair = TronService.generateTron(seedBytes, 0, lang);
                info.setTronAddress(tronPair.address());
                info.setTronPrivateHex(tronPair.privateHex());
            }

            return info;
        } catch (Exception e) {
            log.error("Failed to generate wallet", e);
            throw new RuntimeException(Messages.get(Messages.ERR_GEN_FAILED, lang) + e.getMessage(), e);
        }
    }

    /**
     * Batch generate multiple wallets (Simplified Chinese exception messages by default).
     * @param count number of wallets to generate
     * @return wallet list
     */
    public List<WalletInfo> generateBatch(int count) {
        return generateBatch(count, Language.ZH_CN);
    }

    /**
     * Batch generate multiple wallets.
     * @param count number of wallets to generate
     * @param lang exception message language
     * @return wallet list
     */
    public List<WalletInfo> generateBatch(int count, Language lang) {
        return generateBatch(count, lang, Chain.all());
    }

    /**
     * Batch generate multiple wallets for selected chains.
     * @param count number of wallets to generate
     * @param lang exception message language
     * @param chains chains to derive
     * @return wallet list
     */
    public List<WalletInfo> generateBatch(int count, Language lang, Set<Chain> chains) {
        List<WalletInfo> list = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            list.add(generateOne(lang, chains));
        }
        return list;
    }

    /**
     * Generate a wallet from a user-provided 12-word mnemonic
     * (BIP39 validation should be done before calling; Simplified Chinese exception
     * messages by default).
     * @param mnemonic 12 English mnemonic words (normalized to lowercase)
     * @return wallet information
     */
    public WalletInfo generateFromMnemonic(List<String> mnemonic) {
        return generateFromMnemonic(mnemonic, 0);
    }

    /**
     * Generate a wallet from a user-provided 12-word mnemonic
     * (BIP39 validation should be done before calling).
     * @param mnemonic 12 English mnemonic words (normalized to lowercase)
     * @param lang exception message language
     * @return wallet information
     */
    public WalletInfo generateFromMnemonic(List<String> mnemonic, Language lang) {
        return generateFromMnemonic(mnemonic, 0, lang);
    }

    /**
     * Generate a wallet at a specified index from a user-provided 12-word mnemonic
     * (BIP39 validation should be done before calling; Simplified Chinese exception
     * messages by default).
     * @param mnemonic 12 English mnemonic words (normalized to lowercase)
     * @param index address index
     * @return wallet information
     */
    public WalletInfo generateFromMnemonic(List<String> mnemonic, int index) {
        return generateFromMnemonic(mnemonic, index, Language.ZH_CN);
    }

    /**
     * Generate a wallet at a specified index from a user-provided 12-word mnemonic
     * (BIP39 validation should be done before calling).
     * @param mnemonic 12 English mnemonic words (normalized to lowercase)
     * @param index address index
     * @param lang exception message language
     * @return wallet information
     */
    public WalletInfo generateFromMnemonic(List<String> mnemonic, int index, Language lang) {
        return generateFromMnemonic(mnemonic, index, lang, Chain.all());
    }

    /**
     * Generate a wallet at a specified index from a mnemonic and selected chains.
     * @param mnemonic 12 English mnemonic words
     * @param index address index
     * @param lang exception message language
     * @param requestedChains chains to derive
     * @return wallet information
     */
    public WalletInfo generateFromMnemonic(List<String> mnemonic, int index, Language lang,
                                           Set<Chain> requestedChains) {
        try {
            // BIP32 seed (empty passphrase)
            DeterministicSeed seed = new DeterministicSeed(mnemonic, null, "", 0L);
            byte[] seedBytes = seed.getSeedBytes();

            WalletInfo info = new WalletInfo();
            info.setMnemonic(mnemonic);
            Set<Chain> chains = new LinkedHashSet<>(Chain.resolve(requestedChains));

            if (chains.remove(Chain.BTC_LEGACY)) {
                BTCService.BtcPair legacy = BTCService.generateLegacy(seedBytes, index);
                info.setBtcLegacyAddress(legacy.address());
                info.setBtcLegacyWif(legacy.wif());
            }
            if (chains.remove(Chain.BTC_SEGWIT)) {
                BTCService.BtcPair segwit = BTCService.generateSegwit(seedBytes, index);
                info.setBtcSegwitAddress(segwit.address());
                info.setBtcSegwitWif(segwit.wif());
            }
            if (chains.remove(Chain.ETH)) {
                ETHService.EthPair ethPair = ETHService.generateEth(seedBytes, index);
                info.setEthAddress(ethPair.address());
                info.setEthPrivateHex(ethPair.privateHex());
            }
            if (chains.remove(Chain.SOL)) {
                SolanaService.SolPair solPair = SolanaService.generateSol(seedBytes, index);
                info.setSolAddress(solPair.address());
                info.setSolPrivate(solPair.privateEncoded());
            }
            if (chains.remove(Chain.TRON)) {
                TronService.TronPair tronPair = TronService.generateTron(seedBytes, index, lang);
                info.setTronAddress(tronPair.address());
                info.setTronPrivateHex(tronPair.privateHex());
            }

            return info;
        } catch (Exception e) {
            log.error("Failed to generate wallet from mnemonic", e);
            throw new RuntimeException(Messages.get(Messages.ERR_GEN_MNEMONIC_FAILED, lang) + e.getMessage(), e);
        }
    }
}
