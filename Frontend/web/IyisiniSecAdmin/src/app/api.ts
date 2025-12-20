import { createApi, fetchBaseQuery } from '@reduxjs/toolkit/query/react';

export const api = createApi({
  reducerPath: 'api',
  baseQuery: fetchBaseQuery({ 
    baseUrl: import.meta.env.VITE_API_URL,
    prepareHeaders: (headers) => {
      // FormData için Content-Type header'ı tarayıcı tarafından otomatik ayarlanmalı
      // RTK Query otomatik olarak JSON için 'application/json' ekler
      // FormData gönderildiğinde tarayıcı 'multipart/form-data' boundary ile birlikte ayarlar
      return headers;
    },
  }),
  endpoints: () => ({}),
  tagTypes: ["Brand", "Category", "Product", "ProductVariant", "User", "DietaryPreference"],
});
