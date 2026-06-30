import React from 'react';
import {
  Modal,
  ScrollView,
  StyleSheet,
  Text,
  TouchableOpacity,
  View,
} from 'react-native';
import type {ParsedResult} from '../types';

interface Props {
  result: ParsedResult | null;
  visible: boolean;
  onClose: () => void;
}

function getConfidenceColor(confidence: number): string {
  if (confidence >= 0.9) return '#4ade80';
  if (confidence >= 0.7) return '#facc15';
  if (confidence >= 0.5) return '#fb923c';
  return '#f87171';
}

function FieldRow({label, value}: {label: string; value: string | null | undefined}) {
  return (
    <View style={styles.fieldRow}>
      <Text style={styles.fieldLabel}>{label}</Text>
      <Text style={styles.fieldValue}>{value ?? '-'}</Text>
    </View>
  );
}

export function DetailModal({result, visible, onClose}: Props) {
  if (!result) return null;

  const isIncluded = result.decision === 'INCLUDE';
  const txn = result.transaction;
  const confColor = getConfidenceColor(result.confidence);

  return (
    <Modal
      visible={visible}
      animationType="slide"
      transparent
      onRequestClose={onClose}>
      <View style={styles.overlay}>
        <View style={styles.container}>
          <View style={styles.header}>
            <Text style={styles.headerTitle}>SMS Detail</Text>
            <TouchableOpacity onPress={onClose} style={styles.closeButton}>
              <Text style={styles.closeText}>Close</Text>
            </TouchableOpacity>
          </View>

          <ScrollView style={styles.scrollContent}>
            <View style={styles.section}>
              <Text style={styles.sectionTitle}>Raw SMS</Text>
              <View style={styles.smsBox}>
                <Text style={styles.smsText}>{result.rawSms}</Text>
              </View>
            </View>

            <View style={styles.section}>
              <Text style={styles.sectionTitle}>Decision</Text>
              <View style={styles.decisionRow}>
                <View
                  style={[
                    styles.decisionBadge,
                    isIncluded ? styles.includeBadge : styles.excludeBadge,
                  ]}>
                  <Text
                    style={[
                      styles.decisionText,
                      isIncluded
                        ? styles.includeText
                        : styles.excludeText,
                    ]}>
                    {result.decision}
                  </Text>
                </View>
                <View style={styles.confidenceBlock}>
                  <View
                    style={[
                      styles.confidenceDot,
                      {backgroundColor: confColor},
                    ]}
                  />
                  <Text style={[styles.confidenceText, {color: confColor}]}>
                    {Math.round(result.confidence * 100)}% confidence
                  </Text>
                </View>
              </View>
            </View>

            {!isIncluded && result.excludeReason && (
              <View style={styles.section}>
                <Text style={styles.sectionTitle}>Exclude Reason</Text>
                <View style={styles.reasonChip}>
                  <Text style={styles.reasonText}>{result.excludeReason}</Text>
                </View>
              </View>
            )}

            {isIncluded && txn && (
              <View style={styles.section}>
                <Text style={styles.sectionTitle}>Transaction Details</Text>
                <View style={styles.fieldCard}>
                  <FieldRow
                    label="Amount"
                    value={`${txn.currency} ${txn.amount.toLocaleString('en-IN', {maximumFractionDigits: 2})}`}
                  />
                  <FieldRow label="Bank" value={txn.bank} />
                  <FieldRow label="Card" value={txn.cardLastFour ? `**${txn.cardLastFour}` : null} />
                  <FieldRow label="Merchant" value={txn.merchant} />
                  <FieldRow label="Type" value={txn.type} />
                  <FieldRow label="Date" value={txn.date} />
                </View>
              </View>
            )}
          </ScrollView>
        </View>
      </View>
    </Modal>
  );
}

const styles = StyleSheet.create({
  overlay: {
    flex: 1,
    backgroundColor: 'rgba(0,0,0,0.7)',
    justifyContent: 'flex-end',
  },
  container: {
    backgroundColor: '#1a1a2e',
    borderTopLeftRadius: 20,
    borderTopRightRadius: 20,
    maxHeight: '85%',
  },
  header: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'center',
    padding: 16,
    borderBottomWidth: 1,
    borderBottomColor: '#2d2d44',
  },
  headerTitle: {
    fontSize: 18,
    fontWeight: '700',
    color: '#e0e0e0',
  },
  closeButton: {
    paddingHorizontal: 14,
    paddingVertical: 6,
    backgroundColor: '#2d2d44',
    borderRadius: 16,
  },
  closeText: {
    fontSize: 13,
    color: '#9ca3af',
    fontWeight: '600',
  },
  scrollContent: {
    padding: 16,
  },
  section: {
    marginBottom: 20,
  },
  sectionTitle: {
    fontSize: 12,
    fontWeight: '600',
    color: '#9ca3af',
    marginBottom: 8,
    textTransform: 'uppercase',
    letterSpacing: 0.5,
  },
  smsBox: {
    backgroundColor: '#0f3460',
    padding: 12,
    borderRadius: 8,
  },
  smsText: {
    fontSize: 13,
    color: '#e0e0e0',
    lineHeight: 20,
  },
  decisionRow: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: 12,
  },
  decisionBadge: {
    paddingHorizontal: 12,
    paddingVertical: 6,
    borderRadius: 16,
  },
  includeBadge: {
    backgroundColor: '#064e3b',
  },
  excludeBadge: {
    backgroundColor: '#3b2020',
  },
  decisionText: {
    fontSize: 13,
    fontWeight: '700',
  },
  includeText: {
    color: '#4ade80',
  },
  excludeText: {
    color: '#f87171',
  },
  confidenceBlock: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: 6,
  },
  confidenceDot: {
    width: 8,
    height: 8,
    borderRadius: 4,
  },
  confidenceText: {
    fontSize: 13,
    fontWeight: '600',
  },
  reasonChip: {
    alignSelf: 'flex-start',
    backgroundColor: '#3b2020',
    paddingHorizontal: 12,
    paddingVertical: 6,
    borderRadius: 12,
  },
  reasonText: {
    fontSize: 13,
    fontWeight: '600',
    color: '#f87171',
  },
  fieldCard: {
    backgroundColor: '#16213e',
    borderRadius: 10,
    padding: 12,
  },
  fieldRow: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    paddingVertical: 8,
    borderBottomWidth: 1,
    borderBottomColor: '#1a1a2e',
  },
  fieldLabel: {
    fontSize: 13,
    color: '#9ca3af',
  },
  fieldValue: {
    fontSize: 13,
    fontWeight: '600',
    color: '#e0e0e0',
    maxWidth: '60%',
    textAlign: 'right',
  },
});
