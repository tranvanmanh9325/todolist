import { ColorSwatch, ColorSwatchPicker, ColorSwatchPickerItem } from 'react-aria-components';

/** A curated palette: every colour stays visible as a dot on both light and dark glass. */
export const PROJECT_COLORS = [
  '#db4c3f', '#f2762e', '#d99a00', '#4f9d4f', '#12a594',
  '#2f86eb', '#5b6ee1', '#8b5cf6', '#d6409f', '#7a7a85',
] as const;

export function ColorPicker({ label, value, onChange }: { label: string; value: string; onChange: (hex: string) => void }) {
  return (
    <ColorSwatchPicker className="swatches" aria-label={label} value={value}
      onChange={(color) => onChange(color.toString('hex').toLowerCase())}>
      {PROJECT_COLORS.map((color) => (
        <ColorSwatchPickerItem key={color} color={color} className="swatch"><ColorSwatch /></ColorSwatchPickerItem>
      ))}
    </ColorSwatchPicker>
  );
}
