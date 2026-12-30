import type { ReactElement } from 'react';
import { Tooltip, TooltipTrigger, type TooltipProps } from 'react-aria-components';

/** Tooltip in place of the browser's `title` bubble. The child must be focusable through React Aria. */
export function Hint({ label, placement = 'top', isDisabled, children }: {
  label: string;
  placement?: TooltipProps['placement'];
  isDisabled?: boolean;
  children: ReactElement;
}) {
  return (
    <TooltipTrigger delay={400} closeDelay={0} isDisabled={isDisabled}>
      {children}
      <Tooltip className="tooltip" placement={placement} offset={8}>{label}</Tooltip>
    </TooltipTrigger>
  );
}
