import { createContext, useCallback, useContext, useState, type ReactNode } from 'react';
import { Button, Dialog, Heading, Modal, ModalOverlay } from 'react-aria-components';
import { useI18n } from '../../i18n';

interface Request {
  message: string;
  /** The verb on the destructive button, e.g. "Delete". */
  action: string;
}
type Ask = (request: Request) => Promise<boolean>;

const Context = createContext<Ask | null>(null);

/** Replaces window.confirm with a dialog that matches the app and speaks its language. */
export function ConfirmProvider({ children }: { children: ReactNode }) {
  const { t } = useI18n();
  const [pending, setPending] = useState<(Request & { resolve: (ok: boolean) => void }) | null>(null);
  const ask = useCallback<Ask>((request) => new Promise((resolve) => setPending({ ...request, resolve })), []);
  const answer = (ok: boolean) => {
    pending?.resolve(ok);
    setPending(null);
  };
  return (
    <Context value={ask}>
      {children}
      {pending && (
        <ModalOverlay className="overlay" isOpen isDismissable onOpenChange={(open) => { if (!open) answer(false); }}>
          <Modal className="modal confirm">
            <Dialog role="alertdialog" className="modal-body">
              <Heading slot="title">{pending.message}</Heading>
              <div className="form-actions">
                {/* Cancel is focused first, so Enter never destroys anything by accident. */}
                <Button autoFocus onPress={() => answer(false)}>{t('common.cancel')}</Button>
                <Button className="primary" onPress={() => answer(true)}>{pending.action}</Button>
              </div>
            </Dialog>
          </Modal>
        </ModalOverlay>
      )}
    </Context>
  );
}

export function useConfirm(): Ask {
  const ask = useContext(Context);
  if (!ask) throw new Error('ConfirmProvider is missing');
  return ask;
}
