import { cleanup, render, screen, waitForElementToBeRemoved, within } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { useState } from 'react';
import { afterEach, expect, it, vi } from 'vitest';
import { Field } from '../../auth/fields';
import { I18nProvider } from '../../i18n';
import { ConfirmProvider, useConfirm } from './Confirm';
import { DateField } from './DateTime';
import { Modal } from '../Modal';
import { Select } from './Select';

const renderInEnglish = (ui: React.ReactNode) => {
  localStorage.setItem('language-preference', 'en');
  render(<I18nProvider>{ui}</I18nProvider>);
};

afterEach(cleanup);

it('picks an option from a dropdown that lives inside a modal', async () => {
  const onChange = vi.fn();
  renderInEnglish(
    <Modal label="Add task" onClose={() => {}}>
      <Select label="Priority" value="4" onChange={onChange} options={[{ id: '1', label: 'P1' }, { id: '4', label: 'P4' }]} />
    </Modal>,
  );
  await userEvent.click(screen.getByRole('button', { name: /Priority/ }));
  await userEvent.click(within(screen.getByRole('listbox')).getByRole('option', { name: 'P1' }));
  expect(onChange).toHaveBeenCalledWith('1');
  expect(screen.getByRole('dialog', { name: 'Add task' })).toBeDefined();
});

it('resolves a confirmation to false on cancel and true on the action', async () => {
  const answers: boolean[] = [];
  function Ask() {
    const confirm = useConfirm();
    return <button onClick={() => void confirm({ message: 'Delete it?', action: 'Delete' }).then((ok) => answers.push(ok))}>ask</button>;
  }
  renderInEnglish(<ConfirmProvider><Ask /></ConfirmProvider>);
  for (const answer of ['Cancel', 'Delete']) {
    await userEvent.click(screen.getByRole('button', { name: 'ask' }));
    const dialog = screen.getByRole('alertdialog', { name: 'Delete it?' });
    await userEvent.click(within(dialog).getByRole('button', { name: answer }));
  }
  expect(answers).toEqual([false, true]);
  expect(screen.queryByRole('alertdialog')).toBeNull();
});

it('chooses a day in the calendar and can clear it', async () => {
  function Demo() {
    const [value, setValue] = useState<string | null>('2026-12-30');
    return <><DateField label="Date" value={value} onChange={setValue} /><output>{value ?? 'empty'}</output></>;
  }
  renderInEnglish(<Demo />);
  await userEvent.click(screen.getByRole('button', { name: /Open calendar/ }));
  await userEvent.click(screen.getByRole('button', { name: /December 15, 2026/ }));
  expect(screen.getByRole('status').textContent).toBe('2026-12-15');
  if (screen.queryByRole('grid')) await waitForElementToBeRemoved(() => screen.queryByRole('grid'));
  await userEvent.click(screen.getByRole('button', { name: 'Clear: Date' }));
  expect(screen.getByRole('status').textContent).toBe('empty');
});

it('shows a translated message instead of the browser bubble', async () => {
  renderInEnglish(<form><Field label="Email" name="email" type="email" /><button>Send</button></form>);
  await userEvent.click(screen.getByRole('button', { name: 'Send' }));
  expect(await screen.findByText('Please fill in this field')).toBeDefined();
});
