export interface Transaction {
  amount: number;
  currency: string;
  bank: string;
  cardLastFour: string | null;
  merchant: string | null;
  type: 'DEBIT' | 'CREDIT' | 'REFUND';
  date: string | null;
}

export interface ParsedResult {
  rawSms: string;
  decision: 'INCLUDE' | 'EXCLUDE';
  excludeReason: string | null;
  transaction: Transaction | null;
  confidence: number;
}
