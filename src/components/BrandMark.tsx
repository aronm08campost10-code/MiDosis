import React from 'react';

interface BrandMarkProps {
  size?: 'sm' | 'lg';
}

export const BrandMark: React.FC<BrandMarkProps> = ({ size = 'sm' }) => {
  const containerClasses =
    size === 'lg'
      ? 'w-14 h-14 rounded-2xl bg-primary flex items-center justify-center shrink-0'
      : 'w-9 h-9 rounded-[10px] bg-primary flex items-center justify-center shrink-0';

  const svgSize = size === 'lg' ? 30 : 20;

  return (
    <div className={containerClasses} aria-hidden="true">
      <svg
        width={svgSize}
        height={svgSize}
        viewBox="0 0 24 24"
        fill="none"
        xmlns="http://www.w3.org/2000/svg"
      >
        <path d="M10 4H14V10H20V14H14V20H10V14H4V10H10V4Z" fill="#FFFFFF" />
      </svg>
    </div>
  );
};
