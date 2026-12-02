package com.hy.wallet.validation;

import com.hy.wallet.i18n.Language;
import com.hy.wallet.i18n.Messages;
import com.hy.wallet.model.WalletInfo;
import com.hy.wallet.utils.EthChecksum;
import com.hy.wallet.utils.ValidationUtils;
import org.bitcoinj.base.Address;
import org.bitcoinj.base.Base58;
import org.bitcoinj.params.MainNetParams;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Wallet validator.
 * Performs strict validation of addresses and private keys across all chains
 * (including Ethereum EIP-55 checksum) and generates a detailed validation report.
 */
public class Validator {

    /**
     * Perform a full validation of a single wallet and return the report text
     * (Simplified Chinese by default).
     * @param wallet wallet information
     * @return validation report text
     */
    public static String validateWallet(WalletInfo wallet) {
        return validateWallet(wallet, Language.ZH_CN);
    }

    /**
     * Perform a full validation of a single wallet and return the report text
     * in the specified language.
     * @param wallet wallet information
     * @param lang report language
     * @return validation report text
     */
    public static String validateWallet(WalletInfo wallet, Language lang) {
        List<String> report = new ArrayList<>();
        report.add(Messages.get(Messages.REPORT_TITLE, lang));

        // 1) mnemonic word count check
        List<String> m = wallet.getMnemonic();
        boolean mnemonicOk = (m != null && m.size() == 12);
        report.add(Messages.get(Messages.REPORT_MNEMONIC, lang) + passFail(mnemonicOk, lang));

        // 2) BTC Legacy address and WIF
        report.addAll(validateBtcLegacy(wallet.getBtcLegacyAddress(), wallet.getBtcLegacyWif(), lang));

        // 3) BTC SegWit address and WIF
        report.addAll(validateBtcSegwit(wallet.getBtcSegwitAddress(), wallet.getBtcSegwitWif(), lang));

        // 4) ETH address and private key
        report.addAll(validateEth(wallet.getEthAddress(), wallet.getEthPrivateHex(), lang));

        // 5) SOL address and private key (Base58 64 bytes)
        report.addAll(validateSol(wallet.getSolAddress(), wallet.getSolPrivate(), lang));

        // 6) TRON address and private key
        report.addAll(validateTron(wallet.getTronAddress(), wallet.getTronPrivateHex(), lang));

        return String.join(System.lineSeparator(), report);
    }

    /** PASS/FAIL message for a validation result */
    private static String passFail(boolean ok, Language lang) {
        return Messages.get(ok ? Messages.REPORT_PASS : Messages.REPORT_FAIL, lang);
    }

    /** BTC Legacy validation */
    private static List<String> validateBtcLegacy(String address, String wif, Language lang) {
        List<String> lines = new ArrayList<>();
        lines.add(Messages.get(Messages.REPORT_BTC_LEGACY_FORMAT, lang) + passFail(ValidationUtils.isValidBtcP2pkh(address), lang));
        // parse the address (strict parsing via bitcoinj)
        boolean parseOk;
        try { Address.fromString(MainNetParams.get(), address); parseOk = true; } catch (Exception e) { parseOk = false; }
        lines.add(Messages.get(Messages.REPORT_BTC_LEGACY_PARSE, lang) + passFail(parseOk, lang));
        // WIF validation
        lines.add(Messages.get(Messages.REPORT_BTC_LEGACY_WIF, lang) + passFail(isValidWif(wif), lang));
        return lines;
    }

    /** BTC SegWit validation */
    private static List<String> validateBtcSegwit(String address, String wif, Language lang) {
        List<String> lines = new ArrayList<>();
        lines.add(Messages.get(Messages.REPORT_BTC_SEGWIT_FORMAT, lang) + passFail(ValidationUtils.isValidBtcBech32(address), lang));
        boolean parseOk;
        try { Address.fromString(MainNetParams.get(), address); parseOk = true; } catch (Exception e) { parseOk = false; }
        lines.add(Messages.get(Messages.REPORT_BTC_SEGWIT_PARSE, lang) + passFail(parseOk, lang));
        lines.add(Messages.get(Messages.REPORT_BTC_SEGWIT_WIF, lang) + passFail(isValidWif(wif), lang));
        return lines;
    }

    /** ETH validation (including EIP-55) */
    private static List<String> validateEth(String address, String privateHex, Language lang) {
        List<String> lines = new ArrayList<>();
        // EIP-55 checksum validation
        boolean eip55 = EthChecksum.isValidChecksumAddress(address);
        lines.add(Messages.get(Messages.REPORT_ETH_EIP55, lang) + passFail(eip55, lang));
        // format validation (0x + 40 hex chars)
        lines.add(Messages.get(Messages.REPORT_ETH_REGEX, lang) + passFail(ValidationUtils.isValidEth(address), lang));
        // private key validation: 0x + 64 lowercase hex chars
        boolean privFmt = isHex64LowerWith0x(privateHex);
        lines.add(Messages.get(Messages.REPORT_ETH_PRIV, lang) + passFail(privFmt, lang));
        return lines;
    }

    /** Solana validation */
    private static List<String> validateSol(String address, String privateBase58, Language lang) {
        List<String> lines = new ArrayList<>();
        lines.add(Messages.get(Messages.REPORT_SOL_ADDR, lang) + passFail(ValidationUtils.isValidSol(address), lang));
        // private key Base58 length validation (should decode to 64 bytes)
        boolean privOk;
        try { byte[] dec = Base58.decode(privateBase58); privOk = (dec.length == 64); } catch (Exception e) { privOk = false; }
        lines.add(Messages.get(Messages.REPORT_SOL_PRIV, lang) + passFail(privOk, lang));
        return lines;
    }

    /** TRON validation */
    private static List<String> validateTron(String address, String privateHex, Language lang) {
        List<String> lines = new ArrayList<>();
        lines.add(Messages.get(Messages.REPORT_TRON_ADDR, lang) + passFail(ValidationUtils.isValidTron(address), lang));
        // private key validation: 0x + 64 lowercase hex chars
        boolean privFmt = isHex64LowerWith0x(privateHex);
        lines.add(Messages.get(Messages.REPORT_TRON_PRIV, lang) + passFail(privFmt, lang));
        return lines;
    }

    /** Validate WIF format (Base58Check verification + version byte 0x80) */
    private static boolean isValidWif(String wif) {
        try {
            byte[] all = Base58.decode(wif);
            if (all.length != 37 && all.length != 38) return false; // 1+32+4 or 1+32+1+4
            int payloadLen = all.length - 4;
            byte[] payload = Arrays.copyOfRange(all, 0, payloadLen);
            byte[] checksum = Arrays.copyOfRange(all, payloadLen, all.length);
            byte[] cs = doubleSha256(payload);
            for (int i = 0; i < 4; i++) if (cs[i] != checksum[i]) return false;
            // version byte must be 0x80 (mainnet)
            return (payload[0] & 0xFF) == 0x80;
        } catch (Exception e) {
            return false;
        }
    }

    /** Apply double SHA-256 to the input data */
    private static byte[] doubleSha256(byte[] input) {
        try {
            java.security.MessageDigest md = java.security.MessageDigest.getInstance("SHA-256");
            byte[] first = md.digest(input);
            return md.digest(first);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /** Check whether the private key is 0x-prefixed + 64 lowercase hex chars */
    private static boolean isHex64LowerWith0x(String hex) {
        if (hex == null || !hex.startsWith("0x")) return false;
        String s = hex.substring(2);
        return s.matches("[0-9a-f]{64}");
    }
}
