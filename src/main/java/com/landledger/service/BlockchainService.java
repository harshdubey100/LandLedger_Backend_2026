package com.landledger.service;

import com.landledger.config.BlockchainProperties;
import org.springframework.stereotype.Service;
import org.web3j.abi.FunctionEncoder;
import org.web3j.abi.datatypes.Function;
import org.web3j.abi.datatypes.Utf8String;
import org.web3j.abi.datatypes.generated.Bytes32;
import org.web3j.crypto.Credentials;
import org.web3j.crypto.Hash;
import org.web3j.crypto.RawTransaction;
import org.web3j.crypto.TransactionEncoder;
import org.web3j.protocol.Web3j;
import org.web3j.protocol.core.DefaultBlockParameterName;
import org.web3j.protocol.core.methods.response.EthSendTransaction;
import org.web3j.protocol.core.methods.response.TransactionReceipt;
import org.web3j.tx.response.PollingTransactionReceiptProcessor;
import org.web3j.tx.response.TransactionReceiptProcessor;
import org.web3j.utils.Numeric;

import java.math.BigInteger;
import java.util.Arrays;
import java.util.Collections;

@Service
public class BlockchainService {

    private final BlockchainProperties properties;
    private Web3j web3j;
    private Credentials credentials;

    public BlockchainService(BlockchainProperties properties) {
        this.properties = properties;
    }

    private boolean ready() {
        return properties.isEnabled()
                && properties.getContractAddress() != null
                && !properties.getContractAddress().isBlank()
                && properties.getPrivateKey() != null
                && !properties.getPrivateKey().isBlank();
    }

    private synchronized Web3j client() {
        if (web3j == null) {
            web3j = Web3j.build(
                    new org.web3j.protocol.http.HttpService(properties.getRpcUrl())
            );
        }
        return web3j;
    }

    private synchronized Credentials signer() {
        if (credentials == null) {
            credentials = Credentials.create(properties.getPrivateKey());
        }
        return credentials;
    }

    public byte[] bytes32Hash(String value) {
        return Hash.sha3(value.getBytes(java.nio.charset.StandardCharsets.UTF_8));
    }

    public String send(String functionName, String landId, String value1, String value2) throws Exception {

        if (!properties.isEnabled()) {
            return ""; // Explicit database-only mode; no transaction is submitted.
        }
        if (!ready()) {
            throw new IllegalStateException(
                    "Blockchain is enabled but not configured. Check SEPOLIA_RPC_URL, signer key and LAND_REGISTRY_ADDRESS."
            );
        }

        Function function;

        if ("registerLand".equals(functionName)) {
            function = new Function(
                    "registerLand",
                    Arrays.asList(
                            new Utf8String(landId),
                            new Utf8String(value1),
                            new Bytes32(bytes32Hash(value2))
                    ),
                    Collections.emptyList()
            );

        } else if ("transferOwnership".equals(functionName)) {
            function = new Function(
                    "transferOwnership",
                    Arrays.asList(
                            new Utf8String(landId),
                            new Bytes32(bytes32Hash(value1))
                    ),
                    Collections.emptyList()
            );

        } else if ("setLien".equals(functionName) || "setDispute".equals(functionName)) {

            boolean active = Boolean.parseBoolean(value1);

            function = new Function(
                    functionName,
                    Arrays.asList(
                            new Utf8String(landId),
                            new org.web3j.abi.datatypes.Bool(active)
                    ),
                    Collections.emptyList()
            );

        } else {
            throw new IllegalArgumentException("Unknown contract function: " + functionName);
        }

        String data = FunctionEncoder.encode(function);

        BigInteger nonce = client()
                .ethGetTransactionCount(
                        signer().getAddress(),
                        DefaultBlockParameterName.PENDING
                )
                .send()
                .getTransactionCount();

        RawTransaction transaction = RawTransaction.createTransaction(
                nonce,
                BigInteger.valueOf(30_000_000_000L),
                BigInteger.valueOf(properties.getGasLimit()),
                properties.getContractAddress(),
                BigInteger.ZERO,
                data
        );

        byte[] signedTransaction = TransactionEncoder.signMessage(
                transaction,
                properties.getChainId(),
                signer()
        );

        EthSendTransaction response = client()
                .ethSendRawTransaction(Numeric.toHexString(signedTransaction))
                .send();

        if (response.hasError()) {
            throw new IllegalStateException(
                    "Sepolia transaction failed: " + response.getError().getMessage()
            );
        }

        String transactionHash = response.getTransactionHash();
        TransactionReceiptProcessor receiptProcessor =
                new PollingTransactionReceiptProcessor(client(), 1_000, 60);
        TransactionReceipt receipt = receiptProcessor.waitForTransactionReceipt(transactionHash);
        if (!receipt.isStatusOK()) {
            throw new IllegalStateException("Sepolia transaction was mined but reverted: " + transactionHash);
        }
        return transactionHash;
    }

    public String registerLand(String landId, String recordHash, String ownerId) throws Exception {
        return send("registerLand", landId, recordHash, ownerId);
    }

    public String transferOwnership(String landId, String newOwnerId) throws Exception {
        return send("transferOwnership", landId, newOwnerId, null);
    }

    public String setLien(String landId, boolean active) throws Exception {
        return send("setLien", landId, String.valueOf(active), null);
    }

    public String setDispute(String landId, boolean disputed) throws Exception {
        return send("setDispute", landId, String.valueOf(disputed), null);
    }
}