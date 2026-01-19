export function padNumbers(str: string, length: number): string {
  return str.toString().padStart(length, '0');
}
