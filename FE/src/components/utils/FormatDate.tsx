import React from 'react';

interface FormatDateProps {
  date: string | Date;
  includeTime?: boolean;
}

export const FormatDate: React.FC<FormatDateProps> = ({ date, includeTime = false }) => {
  if (!date) return null;
  const d = new Date(date);
  if (isNaN(d.getTime())) return null;

  const options: Intl.DateTimeFormatOptions = {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    ...(includeTime && {
      hour: '2-digit',
      minute: '2-digit',
      second: '2-digit',
    }),
  };

  return <span>{d.toLocaleDateString('vi-VN', options)}</span>;
};
