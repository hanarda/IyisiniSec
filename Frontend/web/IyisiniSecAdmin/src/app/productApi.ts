import { api } from './api';

export interface SubIngredientDto {
  name: string;
  percentage?: number;
  eCode?: string;
}

export interface IngredientDto {
  name: string;
  percentage?: number;
  eCode?: string;
  subIngredients?: SubIngredientDto[];
}

export interface ProductNutritionFactsDto {
  servingSize: string;
  perPortion: string;
  calories?: number;
  fat?: number;
  saturatedFat?: number;
  transFat?: number;
  carbohydrate?: number;
  fibre?: number;
  sugars?: number;
  protein?: number;
  extraFields?: Record<string, any>;
}

export interface GetProductIngredientsAndNutritionQueryResult {
  productId: string;
  ingredients: IngredientDto[];
  nutritionFacts: ProductNutritionFactsDto;
}

export interface CreateProductIngredientsDto {
  productId?: string;
  ingredients: IngredientDto[];
}

export interface CreateProductNutritionFactsDto {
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
  extraFields: Record<string, any>;
}

export interface Product {
  id: string;
  barcode: string;
  productName: string;
  price?: number;
  brandId: string;
  categoryId: string;
  isFinal: boolean;
  ingredients?: IngredientDto[];
  nutritionFacts?: CreateProductNutritionFactsDto;
}

export interface CreateProductRequest {
  barcode: string;
  productName: string;
  price?: number;
  brandId: string;
  categoryId: string;
  isFinal: boolean;
  ingredients: CreateProductIngredientsDto;
  nutritionFacts: CreateProductNutritionFactsDto;
  images?: File[];
}

export interface GetProductsParams {
  currentPage: number;
  size: number;
}

export const productApi = api.injectEndpoints({
  endpoints: (builder) => ({
    getProducts: builder.query<Product[], GetProductsParams>({
      query: ({ currentPage, size }) => ({
        url: '/products',
        params: { CurrentPage: currentPage, Size: size },
      }),
      providesTags: ['Product'],
    }),
    getProductIngredientsAndNutrition: builder.query<GetProductIngredientsAndNutritionQueryResult, string>({
      query: (id) => `/products/${id}/ingredients-nutritions`,
      providesTags: (_result, _error, id) => [{ type: 'Product', id }],
    }),
    createProduct: builder.mutation<Product, FormData>({
      query: (body) => ({
        url: '/products/admin',
        method: 'POST',
        body,
      }),
      invalidatesTags: ['Product'],
    }),
    uploadProductsCsv: builder.mutation<{ message: string }, FormData>({
      query: (body) => ({
        url: '/products/csv',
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
  useGetProductIngredientsAndNutritionQuery,
  useCreateProductMutation,
  useUploadProductsCsvMutation
} = productApi;
