import { Check, ChevronDown } from 'lucide-react';
import type { ReactNode } from 'react';
import { Button, Label, ListBox, ListBoxItem, Popover, Select as AriaSelect, SelectValue } from 'react-aria-components';

export interface Option<K extends string> {
  id: K;
  label: string;
  icon?: ReactNode;
}

interface Props<K extends string> {
  label: string;
  /** Keep the label for screen readers only. */
  hideLabel?: boolean;
  value: K;
  options: Option<K>[];
  onChange: (value: K) => void;
  isDisabled?: boolean;
}

export function Select<K extends string>({ label, hideLabel, value, options, onChange, isDisabled }: Props<K>) {
  return (
    <AriaSelect className="control" value={value} isDisabled={isDisabled} aria-label={hideLabel ? label : undefined}
      onChange={(key) => { if (key !== null) onChange(key as K); }}>
      {!hideLabel && <Label className="control-label">{label}</Label>}
      <Button className="field-box trigger">
        <SelectValue className="trigger-value" />
        <ChevronDown size={15} aria-hidden="true" />
      </Button>
      <Popover className="popover" offset={6}>
        <ListBox className="listbox" items={options}>
          {(option) => (
            <ListBoxItem id={option.id} textValue={option.label} className="option">
              {({ isSelected }) => (
                <>
                  {option.icon}
                  <span className="option-label">{option.label}</span>
                  {isSelected && <Check className="option-check" size={15} aria-hidden="true" />}
                </>
              )}
            </ListBoxItem>
          )}
        </ListBox>
      </Popover>
    </AriaSelect>
  );
}
