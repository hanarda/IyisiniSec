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

// Product Variant types
export interface ProductVariant {
  id?: string;
  productId: string;
  barcode: string;
  weights: string;
  price?: number;
}

export interface CreateProductVariantRequest {
  productId: string;
  barcode: string;
  weights: string;
  price?: number;
}

export interface UpdateProductVariantRequest {
  id: string;
  barcode: string;
  weights: string;
  price?: number;
}

export interface Product {
  id: string;
  productName: string;
  brandId: string;
  categoryId: string;
  brandName?: string;
  categoryName?: string;
  isFinal: boolean;
  ingredients?: IngredientDto[];
  nutritionFacts?: ProductNutritionFactsDto;
  imageUrls?: string[];
}

export interface CreateProductRequest {
  productName: string;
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
    // Product Variant endpoints
    getProductVariants: builder.query<ProductVariant[] | null, string>({
      query: (productId) => ({
        url: '/products/list-barcode',
        method: 'GET',
        params: { id: productId },
      }),
      providesTags: (_result, _error, productId) => [{ type: 'ProductVariant', id: productId }],
    }),
    createProductVariant: builder.mutation<void, CreateProductVariantRequest>({
      query: (arg) => {
        const formData = new FormData();
        formData.append('ProductId', arg.productId);
        formData.append('Barcode', arg.barcode);
        formData.append('Weights', arg.weights);
        if (arg.price !== undefined) formData.append('Price', arg.price.toString());
        return {
          url: '/products/add-barcode',
          method: 'POST',
          body: formData,
        };
      },
      invalidatesTags: (_result, _error, arg) => [{ type: 'ProductVariant', id: arg.productId }],
    }),
    updateProductVariant: builder.mutation<void, UpdateProductVariantRequest>({
      query: (arg) => {
        const formData = new FormData();
        formData.append('Id', arg.id);
        formData.append('Barcode', arg.barcode);
        formData.append('Weights', arg.weights);
        if (arg.price !== undefined) formData.append('Price', arg.price.toString());
        return {
          url: '/products/update-barcode',
          method: 'PUT',
          body: formData,
        };
      },
      invalidatesTags: ['ProductVariant'],
    }),
    // Pending Products endpoint
    getPendingProducts: builder.query<Product[], GetProductsParams>({
      query: ({ currentPage, size }) => ({
        url: '/products/pending',
        params: { CurrentPage: currentPage, Size: size },
      }),
      providesTags: ['Product'],
    }),
    getProductsCount: builder.query<number, void>({
      query: () => 'products/count',
      providesTags: ['Product'],
    }),
    getPendingProductsCount: builder.query<number, void>({
      query: () => 'products/pending-count',
      providesTags: ['Product'],
    }),
    getProductById: builder.query<Product, string>({
      query: (id) => `/products/${id}/details`,
      providesTags: (_result, _error, id) => [{ type: 'Product', id }],
    }),
    approveProduct: builder.mutation<void, string>({
      query: (id) => ({
        url: `/products/${id}/approve`,
        method: 'PUT',
      }),
      invalidatesTags: ['Product'],
    }),
    rejectProduct: builder.mutation<void, string>({
      query: (id) => ({
        url: `/products/${id}`,
        method: 'DELETE',
      }),
      invalidatesTags: ['Product'],
    }),
    updateProduct: builder.mutation<Product, { id: string; formData: FormData }>({
      query: ({ id, formData }) => ({
        url: `/products/${id}`,
        method: 'PUT',
        body: formData,
      }),
      invalidatesTags: (_result, _error, { id }) => [{ type: 'Product', id }, 'Product'],
    }),
    uploadProductImage: builder.mutation<void, { id: string; file: File }>({
      query: ({ id, file }) => {
        const formData = new FormData();
        formData.append('file', file);
        return {
          url: `/products/${id}/images`,
          method: 'POST',
          body: formData,
        };
      },
      invalidatesTags: (_result, _error, { id }) => [{ type: 'Product', id }],
    }),
  }),
  overrideExisting: false,
});

export const {
  useGetProductsQuery,
  useGetProductIngredientsAndNutritionQuery,
  useCreateProductMutation,
  useUploadProductsCsvMutation,
  useGetProductVariantsQuery,
  useCreateProductVariantMutation,
  useUpdateProductVariantMutation,
  useGetPendingProductsQuery,
  useGetProductsCountQuery,
  useGetPendingProductsCountQuery,
  useGetProductByIdQuery,
  useApproveProductMutation,
  useRejectProductMutation,
  useUpdateProductMutation,
  useUploadProductImageMutation,
} = productApi;
