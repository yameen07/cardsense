import React from 'react';
import {StyleSheet, Text, View} from 'react-native';
import type {ParsedResult} from '../types';

interface Props {
  results: ParsedResult[];
}

export function SummaryHeader({results}: Props) {
  const included = results.filter(r => r.decision === 'INCLUDE');
  const excluded = results.filter(r => r.decision === 'EXCLUDE');

  const inrDebit = included
    .filter(r => r.transaction?.currency === 'INR' && r.transaction.type === 'DEBIT')
    .reduce((sum, r) => sum + (r.transaction?.amount ?? 0), 0);

  const inrCreditRefund = included
    .filter(
      r =>
        r.transaction?.currency === 'INR' &&
        (r.transaction.type === 'CREDIT' || r.transaction.type === 'REFUND'),
    )
    .reduce((sum, r) => sum + (r.transaction?.amount ?? 0), 0);

  const excludeReasonCounts: Record<string, number> = {};
  for (const r of excluded) {
    const reason = r.excludeReason ?? 'UNKNOWN';
    excludeReasonCounts[reason] = (excludeReasonCounts[reason] ?? 0) + 1;
  }

  const topExclusions = Object.entries(excludeReasonCounts)
    .sort((a, b) => b[1] - a[1])
    .slice(0, 5);

  const formatAmount = (amount: number) =>
    amount.toLocaleString('en-IN', {maximumFractionDigits: 2});

  return (
    <View style={styles.container}>
      <Text style={styles.title}>SMS Parse Summary</Text>

      <View style={styles.statsRow}>
        <View style={[styles.statCard, styles.includedCard]}>
          <Text style={styles.statNumber}>{included.length}</Text>
          <Text style={styles.statLabel}>Included</Text>
        </View>
        <View style={[styles.statCard, styles.excludedCard]}>
          <Text style={styles.statNumber}>{excluded.length}</Text>
          <Text style={styles.statLabel}>Excluded</Text>
        </View>
      </View>

      <View style={styles.amountRow}>
        <View style={styles.amountBlock}>
          <Text style={styles.amountLabel}>INR Debit</Text>
          <Text style={styles.amountValue}>
            {'₹'}{formatAmount(inrDebit)}
          </Text>
        </View>
        <View style={styles.amountBlock}>
          <Text style={styles.amountLabel}>INR Credit/Refund</Text>
          <Text style={[styles.amountValue, styles.creditAmount]}>
            {'₹'}{formatAmount(inrCreditRefund)}
          </Text>
        </View>
      </View>

      {topExclusions.length > 0 && (
        <View style={styles.exclusionsBlock}>
          <Text style={styles.exclusionsTitle}>Top Exclusions</Text>
          <View style={styles.exclusionChips}>
            {topExclusions.map(([reason, count]) => (
              <View key={reason} style={styles.chip}>
                <Text style={styles.chipText}>
                  {reason}: {count}
                </Text>
              </View>
            ))}
          </View>
        </View>
      )}
    </View>
  );
}

const styles = StyleSheet.create({
  container: {
    backgroundColor: '#1a1a2e',
    padding: 16,
    borderRadius: 12,
    margin: 12,
  },
  title: {
    fontSize: 18,
    fontWeight: '700',
    color: '#e0e0e0',
    marginBottom: 12,
  },
  statsRow: {
    flexDirection: 'row',
    gap: 10,
    marginBottom: 12,
  },
  statCard: {
    flex: 1,
    padding: 12,
    borderRadius: 8,
    alignItems: 'center',
  },
  includedCard: {
    backgroundColor: '#16213e',
    borderLeftWidth: 3,
    borderLeftColor: '#4ade80',
  },
  excludedCard: {
    backgroundColor: '#16213e',
    borderLeftWidth: 3,
    borderLeftColor: '#f87171',
  },
  statNumber: {
    fontSize: 28,
    fontWeight: '800',
    color: '#ffffff',
  },
  statLabel: {
    fontSize: 12,
    color: '#9ca3af',
    marginTop: 2,
  },
  amountRow: {
    flexDirection: 'row',
    gap: 10,
    marginBottom: 12,
  },
  amountBlock: {
    flex: 1,
    backgroundColor: '#16213e',
    padding: 10,
    borderRadius: 8,
  },
  amountLabel: {
    fontSize: 11,
    color: '#9ca3af',
    marginBottom: 4,
  },
  amountValue: {
    fontSize: 16,
    fontWeight: '700',
    color: '#f87171',
  },
  creditAmount: {
    color: '#4ade80',
  },
  exclusionsBlock: {
    marginTop: 4,
  },
  exclusionsTitle: {
    fontSize: 12,
    color: '#9ca3af',
    marginBottom: 6,
  },
  exclusionChips: {
    flexDirection: 'row',
    flexWrap: 'wrap',
    gap: 6,
  },
  chip: {
    backgroundColor: '#2d2d44',
    paddingHorizontal: 8,
    paddingVertical: 4,
    borderRadius: 12,
  },
  chipText: {
    fontSize: 11,
    color: '#d1d5db',
  },
});
