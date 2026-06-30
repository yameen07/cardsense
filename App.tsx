import React, {useCallback, useEffect, useState} from 'react';
import {
  FlatList,
  StatusBar,
  StyleSheet,
  Text,
  View,
} from 'react-native';
import {
  SafeAreaProvider,
  useSafeAreaInsets,
} from 'react-native-safe-area-context';
import {DetailModal} from './src/components/DetailModal';
import {ResultRow} from './src/components/ResultRow';
import {SummaryHeader} from './src/components/SummaryHeader';
import {parseSms} from './src/native/SmsParser';
import type {ParsedResult} from './src/types';
import samples from './samples.json';

function App() {
  return (
    <SafeAreaProvider>
      <StatusBar barStyle="light-content" backgroundColor="#0f0f23" />
      <HomeScreen />
    </SafeAreaProvider>
  );
}

function HomeScreen() {
  const insets = useSafeAreaInsets();
  const [results, setResults] = useState<ParsedResult[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [selectedResult, setSelectedResult] = useState<ParsedResult | null>(null);

  useEffect(() => {
    const run = async () => {
      try {
        const smsTexts = samples.map(s => s.text);
        const parsed = await parseSms(smsTexts);
        setResults(parsed);
      } catch (e: any) {
        setError(e.message ?? 'Failed to parse SMS');
      } finally {
        setLoading(false);
      }
    };
    run();
  }, []);

  const renderItem = useCallback(
    ({item, index}: {item: ParsedResult; index: number}) => (
      <ResultRow
        result={item}
        index={index}
        onPress={() => setSelectedResult(item)}
      />
    ),
    [],
  );

  const keyExtractor = useCallback(
    (_: ParsedResult, index: number) => index.toString(),
    [],
  );

  if (loading) {
    return (
      <View style={[styles.centered, {paddingTop: insets.top}]}>
        <Text style={styles.loadingText}>Parsing SMS messages...</Text>
      </View>
    );
  }

  if (error) {
    return (
      <View style={[styles.centered, {paddingTop: insets.top}]}>
        <Text style={styles.errorText}>Error: {error}</Text>
      </View>
    );
  }

  return (
    <View style={[styles.screen, {paddingTop: insets.top}]}>
      <FlatList
        data={results}
        keyExtractor={keyExtractor}
        renderItem={renderItem}
        ListHeaderComponent={<SummaryHeader results={results} />}
        contentContainerStyle={styles.listContent}
      />
      <DetailModal
        result={selectedResult}
        visible={selectedResult !== null}
        onClose={() => setSelectedResult(null)}
      />
    </View>
  );
}

const styles = StyleSheet.create({
  screen: {
    flex: 1,
    backgroundColor: '#0f0f23',
  },
  centered: {
    flex: 1,
    backgroundColor: '#0f0f23',
    justifyContent: 'center',
    alignItems: 'center',
  },
  loadingText: {
    color: '#9ca3af',
    fontSize: 16,
  },
  errorText: {
    color: '#f87171',
    fontSize: 14,
    padding: 20,
    textAlign: 'center',
  },
  listContent: {
    paddingBottom: 24,
  },
});

export default App;
