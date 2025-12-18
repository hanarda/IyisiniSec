import { api } from './api';

export interface Category {
  id: string | number;
  categoryName: string;
  parentId?: string | number | null;
}

export interface ParentCategories {
  id: string | number;
  categoryName: string;
  imageUrl?: string | null;
}

export interface CreateCategoryRequest {
  categoryName: string;
  parentId?: string | null;
  // Note: ImageFile is sent via FormData, not included in this interface
}

export const categoryApi = api.injectEndpoints({
  endpoints: (builder) => ({
    getCategories: builder.query<ParentCategories[], void>({
      query: () => '/categories/allparents',
      providesTags: ['Category'],
    }),
    getChildCategories: builder.query<Category[], string | number>({
      query: (parentId) => `/categories/${parentId}/children`,
      providesTags: ['Category'],
    }),
    createCategory: builder.mutation<Category, FormData>({
      query: (formData) => ({
        url: '/categories',
        method: 'POST',
        body: formData,
      }),
      invalidatesTags: ['Category'],
    }),
    getCategoriesCount: builder.query<number, void>({
      query: () => 'categories/count',
      providesTags: ['Category'],
    }),
  }),
  overrideExisting: false,
});

export const { 
  useGetCategoriesQuery, 
  useGetChildCategoriesQuery, 
  useCreateCategoryMutation,
  useGetCategoriesCountQuery,
} = categoryApi;
