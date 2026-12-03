import React, { useMemo } from 'react';
import { cosmoBridge } from '../bridge/sharedBridge';

const iconUrlCache = new Map<string, string>();

function getIconDataUrl(itemId: string): string {
  if (!itemId) return '';
  const cached = iconUrlCache.get(itemId);
  if (cached) return cached;

  const rgba = cosmoBridge.getItemIconRgba(itemId);
  const canvas = document.createElement('canvas');
  canvas.width = 16;
  canvas.height = 16;
  const ctx = canvas.getContext('2d');
  if (!ctx) return '';

  const imgData = ctx.createImageData(16, 16);
  const data = imgData.data;
  for (let i = 0; i < data.length && i < rgba.length; i++) {
    data[i] = rgba[i] & 0xff;
  }
  ctx.putImageData(imgData, 0, 0);
  const url = canvas.toDataURL('image/png');
  iconUrlCache.set(itemId, url);
  return url;
}

interface ItemIconProps {
  itemId: string;
  alt?: string;
  className?: string;
}

export const ItemIcon: React.FC<ItemIconProps> = ({ itemId, alt, className = 'w-8 h-8' }) => {
  const src = useMemo(() => getIconDataUrl(itemId), [itemId]);
  if (!src) return null;
  return (
    <img
      src={src}
      alt={alt || itemId}
      className={className}
      style={{ imageRendering: 'pixelated' }}
      draggable={false}
    />
  );
};
