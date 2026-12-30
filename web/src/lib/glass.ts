import { useEffect, type RefObject } from 'react';

const media = (query: string) => window.matchMedia?.(query).matches ?? false;

/** One listener for the whole app: lights the `.spot` surface under the pointer and tilts `.tilt`. */
export function useGlassLight() {
  useEffect(() => {
    if (media('(prefers-reduced-motion: reduce)')) return;
    function move(event: PointerEvent) {
      if (!(event.target instanceof Element)) return;
      const spot = event.target.closest<HTMLElement>('.spot');
      if (spot) {
        const box = spot.getBoundingClientRect();
        spot.style.setProperty('--mx', `${event.clientX - box.left}px`);
        spot.style.setProperty('--my', `${event.clientY - box.top}px`);
      }
      const tilt = event.target.closest<HTMLElement>('.tilt')?.querySelector<HTMLElement>('.stage');
      if (tilt) {
        tilt.style.setProperty('--tilt-y', `${(event.clientX / window.innerWidth - 0.75) * 24}deg`);
        tilt.style.setProperty('--tilt-x', `${(0.5 - event.clientY / window.innerHeight) * 14}deg`);
      }
    }
    document.addEventListener('pointermove', move, { passive: true });
    return () => document.removeEventListener('pointermove', move);
  }, []);
}

/**
 * Displacement map for a rounded pane: neutral grey in the middle, red/blue ramps at the rim, so
 * only the edges bend what is behind them, like a lens.
 */
export function lensMap(width: number, height: number, radius: number, rim: number) {
  const svg =
    `<svg xmlns="http://www.w3.org/2000/svg" width="${width}" height="${height}">` +
    `<linearGradient id="x"><stop stop-color="#f00"/><stop offset="1" stop-color="#000"/></linearGradient>` +
    `<linearGradient id="y" x2="0" y2="1"><stop stop-color="#00f"/><stop offset="1" stop-color="#000"/></linearGradient>` +
    `<rect width="100%" height="100%" fill="#000"/>` +
    `<rect width="100%" height="100%" rx="${radius}" fill="url(#x)"/>` +
    `<rect width="100%" height="100%" rx="${radius}" fill="url(#y)" style="mix-blend-mode:screen"/>` +
    `<rect x="${rim}" y="${rim}" width="${Math.max(width - rim * 2, 0)}" height="${Math.max(height - rim * 2, 0)}" ` +
    `rx="${radius}" fill="#808080" style="filter:blur(${rim / 2}px)"/></svg>`;
  return `data:image/svg+xml,${encodeURIComponent(svg)}`;
}

/** SVG filters inside backdrop-filter only work in Chromium; other engines keep the frosted blur. */
const canRefract = () =>
  'userAgentData' in navigator &&
  !media('(prefers-reduced-transparency: reduce)') &&
  !media('(prefers-contrast: more)');

let filters = 0;

export function useRefraction(ref: RefObject<HTMLElement | null>) {
  useEffect(() => {
    const element = ref.current;
    if (!element || !canRefract()) return;
    const ns = 'http://www.w3.org/2000/svg';
    const id = `lens-${++filters}`;
    const create = (name: string, attributes: Record<string, string>) => {
      const node = document.createElementNS(ns, name);
      Object.entries(attributes).forEach(([key, value]) => node.setAttribute(key, value));
      return node;
    };
    const svg = create('svg', { width: '0', height: '0', 'aria-hidden': 'true' });
    svg.style.position = 'absolute';
    const filter = create('filter', { id, 'color-interpolation-filters': 'sRGB' });
    const image = create('feImage', { result: 'map', x: '0', y: '0' });
    const displace = create('feDisplacementMap', { in: 'SourceGraphic', in2: 'map', scale: '48', xChannelSelector: 'R', yChannelSelector: 'B' });
    filter.append(image, displace);
    svg.append(filter);
    document.body.append(svg);

    const observer = new ResizeObserver(() => {
      const { offsetWidth: width, offsetHeight: height } = element;
      if (!width || !height) return;
      const radius = parseFloat(getComputedStyle(element).borderTopLeftRadius) || 0;
      image.setAttribute('width', String(width));
      image.setAttribute('height', String(height));
      image.setAttribute('href', lensMap(width, height, Math.min(radius, height / 2), 18));
      element.style.backdropFilter = `url(#${id}) blur(14px) saturate(180%)`;
    });
    observer.observe(element);
    return () => {
      observer.disconnect();
      element.style.backdropFilter = '';
      svg.remove();
    };
  }, [ref]);
}
