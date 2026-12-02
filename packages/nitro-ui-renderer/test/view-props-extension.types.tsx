// Checked by `tsc --project tsconfig.test.json`. The augmentation applies to the whole
// program, so the renderer's own sources are checked with it too.
import type { ComponentProps } from 'react'
import {
  Image,
  List,
  MaskedView,
  ScrollView,
  ScrollViewContent,
  Text,
  TextInput,
  View,
  type ListProps,
  type TextInputProps,
} from 'nitro-ui-renderer'
import type { ListHostProps } from '../src/components/List/ListHost'
import type { TextInputHostProps } from '../src/components/TextInput/TextInputHost'

declare module 'nitro-ui-renderer' {
  interface ViewPropsExtension {
    className?: string
  }
}

type Equal<A, B> = (<T>() => T extends A ? 1 : 2) extends (<T>() => T extends B ? 1 : 2) ? true : false
type Assert<T extends true> = T
type ClassNameOf<Props> = 'className' extends keyof Props ? Props['className' & keyof Props] : 'missing'

export type Checks = [
  Assert<Equal<ClassNameOf<ComponentProps<typeof View>>, string | undefined>>,
  Assert<Equal<ClassNameOf<ComponentProps<typeof Text>>, string | undefined>>,
  Assert<Equal<ClassNameOf<ComponentProps<typeof Image>>, string | undefined>>,
  Assert<Equal<ClassNameOf<ComponentProps<typeof TextInput>>, string | undefined>>,
  Assert<Equal<ClassNameOf<TextInputProps>, string | undefined>>,
  Assert<Equal<ClassNameOf<TextInputHostProps>, string | undefined>>,
  Assert<Equal<ClassNameOf<ComponentProps<typeof ScrollView>>, string | undefined>>,
  Assert<Equal<ClassNameOf<ComponentProps<typeof ScrollViewContent>>, string | undefined>>,
  Assert<Equal<ClassNameOf<ComponentProps<typeof MaskedView>>, string | undefined>>,
  Assert<Equal<ClassNameOf<ComponentProps<typeof List>>, string | undefined>>,
  Assert<Equal<ClassNameOf<ListProps<unknown>>, string | undefined>>,
  Assert<Equal<ClassNameOf<ListHostProps>, string | undefined>>,
]

export const elements = [
  <View className="p-4" />,
  <Text className="text-lg">Hello</Text>,
  // @ts-expect-error the added prop keeps its declared type
  <View className={1} />,
  // @ts-expect-error props nobody declared are still rejected
  <View notDeclared="p-4" />,
]
