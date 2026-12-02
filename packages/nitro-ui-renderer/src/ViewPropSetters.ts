import { applyLayoutProps } from "./LayoutPropSetters";
import { applyStyleProps, stylePropSetters } from "./StylePropSetters";
import type { SharedStyleProps } from "./components/View";
import type { GestureRecognizer } from "./specs/Gestures/GestureRecognizer.nitro";
import type { LayoutStyleProps } from "./types/LayoutStyleProps";
import type { View } from "./specs/View.nitro";
import type { ColorValue } from "./ColorValue";

/**
 * Props that other packages add to every component through declaration merging.
 * Only the types change: the renderer skips props that have no setter.
 * Declare them optional. A required prop fails type-checking of the renderer's own sources.
 *
 * ```ts
 * declare module "nitro-ui-renderer" {
 *   interface ViewPropsExtension {
 *     className?: string;
 *   }
 * }
 * ```
 */
export interface ViewPropsExtension {}

export type ViewProps<Background = ColorValue> = ViewPropsExtension & {
  layout?: LayoutStyleProps;
  style?: SharedStyleProps<Background>;

  // Gestures:
  /** Recognizers attached to this view. Each callback receives the view as its second argument. */
  gestureRecognizers?: GestureRecognizer[];
  isUserInteractionEnabled?: boolean
}

export const viewPropsSetters: {
  [propName in keyof ViewProps]: (
    view: View,
    value: ViewProps[propName],
    previousValue?: ViewProps[propName],
  ) => void
} = {
  layout: applyLayoutProps,
  style: (view, style, previousStyle) => {
    applyStyleProps(view, style, previousStyle, stylePropSetters);
  },
  gestureRecognizers: (view, value) => {
    view.setGestureRecognizers(value)
  },
  isUserInteractionEnabled: (view: View, value?: boolean) => {
    view.isUserInteractionEnabled = value ?? true
  },
};
