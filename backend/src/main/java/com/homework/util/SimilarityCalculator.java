package com.homework.util;

import com.homework.dto.SimilarSegmentDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.*;

@Slf4j
@Component
public class SimilarityCalculator {

    private static final int HASH_BITS = 64;
    private static final int GRAM_SIZE = 3;

    public double calculateCosineSimilarity(String text1, String text2) {
        if (text1 == null || text2 == null || text1.isEmpty() || text2.isEmpty()) {
            return 0.0;
        }

        Map<String, Integer> freq1 = getWordFrequency(text1);
        Map<String, Integer> freq2 = getWordFrequency(text2);

        Set<String> allWords = new HashSet<>();
        allWords.addAll(freq1.keySet());
        allWords.addAll(freq2.keySet());

        double dotProduct = 0.0;
        double magnitude1 = 0.0;
        double magnitude2 = 0.0;

        for (String word : allWords) {
            int f1 = freq1.getOrDefault(word, 0);
            int f2 = freq2.getOrDefault(word, 0);
            dotProduct += f1 * f2;
            magnitude1 += f1 * f1;
            magnitude2 += f2 * f2;
        }

        if (magnitude1 == 0 || magnitude2 == 0) {
            return 0.0;
        }

        return dotProduct / (Math.sqrt(magnitude1) * Math.sqrt(magnitude2));
    }

    public long calculateSimHash(String text) {
        if (text == null || text.isEmpty()) {
            return 0;
        }

        int[] vector = new int[HASH_BITS];
        List<String> grams = getNGrams(text, GRAM_SIZE);

        for (String gram : grams) {
            long hash = getHash(gram);
            for (int i = 0; i < HASH_BITS; i++) {
                long bitmask = 1L << i;
                if ((hash & bitmask) != 0) {
                    vector[i]++;
                } else {
                    vector[i]--;
                }
            }
        }

        long simHash = 0;
        for (int i = 0; i < HASH_BITS; i++) {
            if (vector[i] > 0) {
                simHash |= 1L << i;
            }
        }

        return simHash;
    }

    public double calculateSimHashSimilarity(long hash1, long hash2) {
        int hammingDistance = Long.bitCount(hash1 ^ hash2);
        return 1.0 - (double) hammingDistance / HASH_BITS;
    }

    public double calculateCombinedSimilarity(String text1, String text2) {
        double cosineSim = calculateCosineSimilarity(text1, text2);
        long hash1 = calculateSimHash(text1);
        long hash2 = calculateSimHash(text2);
        double simHashSim = calculateSimHashSimilarity(hash1, hash2);
        return (cosineSim * 0.6) + (simHashSim * 0.4);
    }

    public List<SimilarSegmentDTO> findSimilarSegments(String text1, String text2, double threshold) {
        List<SimilarSegmentDTO> similarSegments = new ArrayList<>();

        if (text1 == null || text2 == null || text1.isEmpty() || text2.isEmpty()) {
            return similarSegments;
        }

        int segmentSize = 100;
        int overlap = 50;

        List<String> segments1 = splitIntoSegments(text1, segmentSize, overlap);
        List<String> segments2 = splitIntoSegments(text2, segmentSize, overlap);

        for (int i = 0; i < segments1.size(); i++) {
            String seg1 = segments1.get(i);
            for (int j = 0; j < segments2.size(); j++) {
                String seg2 = segments2.get(j);
                double sim = calculateCosineSimilarity(seg1, seg2);
                if (sim >= threshold) {
                    SimilarSegmentDTO dto = new SimilarSegmentDTO();
                    dto.setText1(seg1);
                    dto.setText2(seg2);
                    dto.setStartIndex1(i * (segmentSize - overlap));
                    dto.setEndIndex1(Math.min(dto.getStartIndex1() + segmentSize, text1.length()));
                    dto.setStartIndex2(j * (segmentSize - overlap));
                    dto.setEndIndex2(Math.min(dto.getStartIndex2() + segmentSize, text2.length()));
                    dto.setSimilarity(sim);
                    similarSegments.add(dto);
                }
            }
        }

        similarSegments.sort((a, b) -> Double.compare(b.getSimilarity(), a.getSimilarity()));
        return similarSegments.stream().limit(20).toList();
    }

    private Map<String, Integer> getWordFrequency(String text) {
        Map<String, Integer> freq = new HashMap<>();
        String[] words = text.toLowerCase().split("[^\\u4e00-\\u9fa5a-zA-Z0-9]+");

        for (String word : words) {
            if (word.length() > 1) {
                freq.put(word, freq.getOrDefault(word, 0) + 1);
            }
        }

        List<String> grams = getNGrams(text.toLowerCase(), 2);
        for (String gram : grams) {
            freq.put(gram, freq.getOrDefault(gram, 0) + 1);
        }

        return freq;
    }

    private List<String> getNGrams(String text, int n) {
        List<String> grams = new ArrayList<>();
        if (text.length() < n) {
            return grams;
        }
        for (int i = 0; i <= text.length() - n; i++) {
            grams.add(text.substring(i, i + n));
        }
        return grams;
    }

    private long getHash(String text) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] digest = md.digest(text.getBytes(StandardCharsets.UTF_8));
            BigInteger bigInt = new BigInteger(1, digest);
            return bigInt.longValue();
        } catch (NoSuchAlgorithmException e) {
            return text.hashCode();
        }
    }

    private List<String> splitIntoSegments(String text, int segmentSize, int overlap) {
        List<String> segments = new ArrayList<>();
        int step = segmentSize - overlap;
        for (int i = 0; i < text.length(); i += step) {
            int end = Math.min(i + segmentSize, text.length());
            segments.add(text.substring(i, end));
        }
        return segments;
    }

    public String determineRiskLevel(double similarity, double threshold) {
        if (similarity >= threshold) {
            return "HIGH";
        } else if (similarity >= threshold * 0.7) {
            return "MEDIUM";
        } else if (similarity >= threshold * 0.4) {
            return "LOW";
        }
        return "NONE";
    }
}
