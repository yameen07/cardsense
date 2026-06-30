import React from 'react';
import {StyleSheet, Text, TouchableOpacity, View} from 'react-native';
import type {ParsedResult} from '../types';

interface Props {
  result: ParsedResult;
  index: number;
  onPress: () => void;
}

function getBankInitials(bank: string): string {
  if (bank === 'Unknown') return '??';
  const words = bank.split(/\s+/);
  if (words.length === 1) return words[0].substring(0, 2).toUpperCase();
  return words
    .slice(0, 2)
    .map(w => w[0])
    .join('')
    .toUpperCase();
}

function getConfidenceColor(confidence: number): string {
  if (confidence >= 0.9) return '#4ade80';
  if (confidence >= 0.7) return '#facc15';
  if (confidence >= 0.5) return '#fb923c';
  return '#f87171';
}

function formatCurrency(amount: number, currency: string): string {
  const symbol =
    currency === 'INR' ? '₹' : currency === 'USD' ? '$' : currency === 'EUR' ? '€' : currency + ' ';
  return `${symbol}${amount.toLocaleString('en-IN', {maximumFractionDigits: 2})}`;
}

export function ResultRow({result, index, onPress}: Props) {
  const isIncluded = result.decision === 'INCLUDE';
  const txn = result.transaction;
  const confColor = getConfidenceColor(result.confidence);

  return (
    <TouchableOpacity
      style={[styles.container, !isIncluded && styles.excludedContainer]}
      onPress={onPress}
      activeOpacity={0.7}>
      <View style={styles.leftSection}>
        <Text style={styles.indexLabel}>#{index + 1}</Text>
        {isIncluded && txn ? (
          <View style={[styles.bankBadge, styles.includedBadge]}>
            <Text style={styles.bankInitials}>{getBankInitials(txn.bank)}</Text>
          </View>
        ) : (
          <View style={[styles.bankBadge, styles.excludedBadge]}>
            <Text style={styles.bankInitials}>--</Text>
          </View>
        )}
      </View>

      <View style={styles.middleSection}>
        {isIncluded && txn ? (
          <>
            <Text style={styles.merchant} numberOfLines={1}>
              {txn.merchant ?? 'Unknown Merchant'}
            </Text>
            <View style={styles.metaRow}>
              <Text style={styles.bank} numberOfLines={1}>{txn.bank}</Text>
              {txn.cardLastFour && (
                <Text style={styles.cardDigits}>**{txn.cardLastFour}</Text>
              )}
              {txn.date && <Text style={styles.date}>{txn.date}</Text>}
            </View>
          </>
        ) : (
          <>
            <View style={styles.reasonChip}>
              <Text style={styles.reasonText}>
                {result.excludeReason ?? 'EXCLUDED'}
              </Text>
            </View>
            <Text style={styles.smsPreview} numberOfLines={1}>
              {result.rawSms.substring(0, 60)}...
            </Text>
          </>
        )}
      </View>

      <View style={styles.rightSection}>
        {isIncluded && txn ? (
          <>
            <Text
              style={[
                styles.amount,
                txn.type === 'REFUND' ? styles.refundAmount : styles.debitAmount,
              ]}>
              {txn.type === 'REFUND' ? '+' : '-'}
              {formatCurrency(txn.amount, txn.currency)}
            </Text>
            <View style={styles.typeRow}>
              <Text
                style={[
                  styles.typeBadge,
                  txn.type === 'REFUND'
                    ? styles.refundBadge
                    : styles.debitBadgeText,
                ]}>
                {txn.type}
              </Text>
            </View>
          </>
        ) : null}
        <View style={styles.confidenceRow}>
          <View
            style={[styles.confidenceDot, {backgroundColor: confColor}]}
          />
          <Text style={[styles.confidenceText, {color: confColor}]}>
            {Math.round(result.confidence * 100)}%
          </Text>
        </View>
      </View>
    </TouchableOpacity>
  );
}

const styles = StyleSheet.create({
  container: {
    flexDirection: 'row',
    backgroundColor: '#16213e',
    marginHorizontal: 12,
    marginVertical: 4,
    padding: 12,
    borderRadius: 10,
    alignItems: 'center',
  },
  excludedContainer: {
    opacity: 0.6,
    backgroundColor: '#1a1a2e',
  },
  leftSection: {
    alignItems: 'center',
    marginRight: 10,
    width: 40,
  },
  indexLabel: {
    fontSize: 9,
    color: '#6b7280',
    marginBottom: 2,
  },
  bankBadge: {
    width: 36,
    height: 36,
    borderRadius: 18,
    justifyContent: 'center',
    alignItems: 'center',
  },
  includedBadge: {
    backgroundColor: '#1e3a5f',
  },
  excludedBadge: {
    backgroundColor: '#2d2d44',
  },
  bankInitials: {
    fontSize: 12,
    fontWeight: '700',
    color: '#e0e0e0',
  },
  middleSection: {
    flex: 1,
    marginRight: 8,
  },
  merchant: {
    fontSize: 14,
    fontWeight: '600',
    color: '#e0e0e0',
    marginBottom: 3,
  },
  metaRow: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: 6,
  },
  bank: {
    fontSize: 11,
    color: '#9ca3af',
  },
  cardDigits: {
    fontSize: 11,
    color: '#6b7280',
  },
  date: {
    fontSize: 11,
    color: '#6b7280',
  },
  reasonChip: {
    alignSelf: 'flex-start',
    backgroundColor: '#3b2020',
    paddingHorizontal: 8,
    paddingVertical: 2,
    borderRadius: 10,
    marginBottom: 4,
  },
  reasonText: {
    fontSize: 10,
    fontWeight: '600',
    color: '#f87171',
  },
  smsPreview: {
    fontSize: 11,
    color: '#6b7280',
  },
  rightSection: {
    alignItems: 'flex-end',
    minWidth: 80,
  },
  amount: {
    fontSize: 14,
    fontWeight: '700',
  },
  debitAmount: {
    color: '#f87171',
  },
  refundAmount: {
    color: '#4ade80',
  },
  typeRow: {
    marginTop: 2,
  },
  typeBadge: {
    fontSize: 9,
    fontWeight: '600',
  },
  debitBadgeText: {
    color: '#9ca3af',
  },
  refundBadge: {
    color: '#4ade80',
  },
  confidenceRow: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: 3,
    marginTop: 4,
  },
  confidenceDot: {
    width: 6,
    height: 6,
    borderRadius: 3,
  },
  confidenceText: {
    fontSize: 10,
    fontWeight: '600',
  },
});
