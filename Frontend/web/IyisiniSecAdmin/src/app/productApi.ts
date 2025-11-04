import { api } from './api';

export interface Ingredient {
  name: string;
  percentage?: number;
  eCode?: string;
}

export interface NutritionFacts {
  productId?: string;
  servingSize: string;
  perPortion: boolean;
  calories: number;
  fat: number;
  saturatedFat: number;
  transFat: number;
  carbohydrate: number;
  sugars: number;
  fibre: number;
  protein: number;
  extraFields?: Record<string, any>;
}

export interface Product {
  id: string;
  barcode: string;
  productName: string;
  price?: number;
  brandId: string;
  categoryId: string;
  isFinal: boolean;
  ingredients?: Ingredient[];
  nutritionFacts?: NutritionFacts;
}

export interface CreateProductRequest {
  barcode: string;
  productName: string;
  price?: number;
  brandId: string;
  categoryId: string;
  isFinal?: boolean;
  ingredients?: Ingredient[];
  nutritionFacts?: NutritionFacts;
}

export const productApi = api.injectEndpoints({
  endpoints: (builder) => ({
    getProducts: builder.query<Product[], void>({
      query: () => '/products',
      providesTags: ['Product'],
    }),
    createProduct: builder.mutation<Product, CreateProductRequest>({
      query: (body) => ({
        url: '/products',
        method: 'POST',
        body,
      }),
      invalidatesTags: ['Product'],
    }),
  }),
  overrideExisting: false,
});

export const {
  useGetProductsQuery,
  useCreateProductMutation
} = productApi;
