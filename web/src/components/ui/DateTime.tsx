import { parseDate, parseTime } from '@internationalized/date';
import { CalendarDays, ChevronLeft, ChevronRight, X } from 'lucide-react';
import {
  Button, Calendar, CalendarCell, CalendarGrid, DateInput, DatePicker, DateSegment, Dialog, Group, Heading, Label,
  Popover, TimeField as AriaTimeField,
} from 'react-aria-components';
import { useI18n } from '../../i18n';

/** A plain button: React Aria would otherwise treat it as the picker's own trigger. */
function Clear({ label, onClear }: { label: string; onClear: () => void }) {
  const { t } = useI18n();
  return (
    <button type="button" className="icon field-action" aria-label={`${t('common.clear')}: ${label}`} onClick={onClear}>
      <X size={14} />
    </button>
  );
}

interface Props {
  label: string;
  /** ISO date (yyyy-MM-dd) or time (HH:mm), as the API uses them. */
  value: string | null;
  onChange: (value: string | null) => void;
  isDisabled?: boolean;
}

export function DateField({ label, value, onChange, isDisabled }: Props) {
  const { t } = useI18n();
  return (
    <DatePicker className="control" value={value ? parseDate(value) : null} isDisabled={isDisabled}
      onChange={(date) => onChange(date ? date.toString() : null)}>
      <Label className="control-label">{label}</Label>
      <Group className="field-box">
        <DateInput className="segments">{(segment) => <DateSegment segment={segment} className="segment" />}</DateInput>
        {value && <Clear label={label} onClear={() => onChange(null)} />}
        <Button className="icon field-action" aria-label={t('calendar.open')}><CalendarDays size={15} /></Button>
      </Group>
      <Popover className="popover" offset={6}>
        <Dialog>
          <Calendar className="calendar">
            <header>
              <Button slot="previous" className="icon" aria-label={t('calendar.previous')}><ChevronLeft size={16} /></Button>
              <Heading />
              <Button slot="next" className="icon" aria-label={t('calendar.next')}><ChevronRight size={16} /></Button>
            </header>
            <CalendarGrid weekdayStyle="short">
              {(date) => <CalendarCell date={date} className="day" />}
            </CalendarGrid>
          </Calendar>
        </Dialog>
      </Popover>
    </DatePicker>
  );
}

export function TimeField({ label, value, onChange, isDisabled }: Props) {
  return (
    <AriaTimeField className="control" value={value ? parseTime(value) : null} isDisabled={isDisabled}
      onChange={(time) => onChange(time ? time.toString().slice(0, 5) : null)}>
      <Label className="control-label">{label}</Label>
      <div className="field-box">
        <DateInput className="segments">{(segment) => <DateSegment segment={segment} className="segment" />}</DateInput>
        {value && !isDisabled && <Clear label={label} onClear={() => onChange(null)} />}
      </div>
    </AriaTimeField>
  );
}
