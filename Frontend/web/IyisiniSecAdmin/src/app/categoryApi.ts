import { api } from './api';

export interface Category {
  id: string | number;
  categoryName: string;
  parentId?: string | number | null;
  imageUrl?: string | null;
}

export interface CreateCategoryRequest {
  categoryName: string;
  parentId?: string | null;
  imageUrl?: string | null;
}

export const categoryApi = api.injectEndpoints({
  endpoints: (builder) => ({
    getCategories: builder.query<Category[], void>({
      query: () => '/categories',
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
  }),
  overrideExisting: false,
});

export const { useGetCategoriesQuery, useCreateCategoryMutation } = categoryApi;
