import { api } from './api';

export const DietaryPreferenceType = {
  Disease: 0 as const,
  Lifestyle: 1 as const,
} as const;

export type DietaryPreferenceType = (typeof DietaryPreferenceType)[keyof typeof DietaryPreferenceType];

export interface DietaryPreferenceDto {
  id: string;
  name: string;
  description: string | null;
  type: DietaryPreferenceType;
}

export interface CreateDietaryPreferenceDto {
  name: string;
  description: string | null;
  type: DietaryPreferenceType;
}

export interface UpdateDietaryPreferenceDto {
  name: string;
  description: string | null;
  type: DietaryPreferenceType;
}

export interface BaseResponse<T> {
  success: boolean;
  data: T;
  message?: string;
}

export const preferencesApi = api.injectEndpoints({
  endpoints: (builder) => ({
    getDietaryPreferences: builder.query<DietaryPreferenceDto[], void>({
      query: () => 'api/Preferences/dietary',
      providesTags: (result) =>
        result
          ? [
              ...result.map(({ id }) => ({ type: 'DietaryPreference' as const, id })),
              { type: 'DietaryPreference', id: 'LIST' },
            ]
          : [{ type: 'DietaryPreference', id: 'LIST' }],
    }),
    createDietaryPreference: builder.mutation<string, CreateDietaryPreferenceDto>({
      query: (body) => ({
        url: 'api/Preferences/dietary',
        method: 'POST',
        body,
      }),
      invalidatesTags: [{ type: 'DietaryPreference', id: 'LIST' }],
    }),
    updateDietaryPreference: builder.mutation<void, { id: string; body: UpdateDietaryPreferenceDto }>({
      query: ({ id, body }) => ({
        url: `api/Preferences/dietary/${id}`,
        method: 'PUT',
        body,
      }),
      invalidatesTags: (_, __, { id }) => [
        { type: 'DietaryPreference', id },
        { type: 'DietaryPreference', id: 'LIST' },
      ],
    }),
    deleteDietaryPreference: builder.mutation<void, string>({
      query: (id) => ({
        url: `api/Preferences/dietary/${id}`,
        method: 'DELETE',
      }),
      invalidatesTags: [{ type: 'DietaryPreference', id: 'LIST' }],
    }),
  }),
});

export const {
  useGetDietaryPreferencesQuery,
  useCreateDietaryPreferenceMutation,
  useUpdateDietaryPreferenceMutation,
  useDeleteDietaryPreferenceMutation,
} = preferencesApi;
