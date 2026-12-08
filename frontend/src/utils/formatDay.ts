/**
 * Formats backend uppercase weekday enums (e.g. "MONDAY") into readable
 * title-cased names ("Monday" or "Mon").
 */
export function formatDayName(day: string, short = false): string {
  if (!day) {
    return '';
  }
  const normalized = day.charAt(0).toUpperCase() + day.slice(1).toLowerCase();
  return short ? normalized.slice(0, 3) : normalized;
}
