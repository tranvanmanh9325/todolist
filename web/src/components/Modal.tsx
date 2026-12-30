import type { ReactNode } from 'react';
import { Dialog, Modal as AriaModal, ModalOverlay } from 'react-aria-components';

/**
 * React Aria rather than the native <dialog>: dropdowns and calendars render in <body>, which would be
 * hidden behind the browser's top layer.
 */
export function Modal({ onClose, label, children }: { onClose: () => void; label: string; children: ReactNode }) {
  return (
    <ModalOverlay className="overlay" isOpen isDismissable onOpenChange={(open) => { if (!open) onClose(); }}>
      <AriaModal className="modal">
        <Dialog className="modal-body" aria-label={label}>{children}</Dialog>
      </AriaModal>
    </ModalOverlay>
  );
}
