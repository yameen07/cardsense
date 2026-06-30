import {NativeModules} from 'react-native';
import type {ParsedResult} from '../types';

const {SmsParserModule} = NativeModules;

export async function parseSms(
  smsList: string[],
): Promise<ParsedResult[]> {
  return SmsParserModule.parseSms(smsList);
}
