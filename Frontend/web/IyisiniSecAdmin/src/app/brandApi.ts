import { api } from './api';

export interface Brand {
  id: string | number;
  brandName: string;
}

export interface CreateBrandRequest {
  brandName: string;
}

export interface GetBrandsParams {
  currentPage: number;
  size: number;
  search?: string;
}


export const brandApi = api.injectEndpoints({
  endpoints: (builder) => ({
    getBrands: builder.query<Brand[], GetBrandsParams>({
      query: ({ currentPage, size, search }) => ({
        url: '/brands',
        params: { CurrentPage: currentPage, Size: size, Search: search },
      }),
      providesTags: ['Brand'],
    }),
    createBrand: builder.mutation<Brand, CreateBrandRequest>({
      query: (body) => ({
        url: '/brands',
        method: 'POST',
        body,
      }),
      invalidatesTags: ['Brand'],
    }),
  }),
  overrideExisting: false,
});

export const { useGetBrandsQuery, useCreateBrandMutation } = brandApi;
