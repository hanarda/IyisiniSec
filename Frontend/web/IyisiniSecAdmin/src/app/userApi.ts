import { api } from './api';

export interface User {
  id: string;
  userName: string;
  firstName: string;
  lastName: string;
  email: string;
  emailVerified: boolean;
  createdDate?: string;
}

export interface PaginationInfo {
  currentPage: number;
  pageSize: number;
  totalCount: number;
  totalPages: number;
  hasNextPage: boolean;
  hasPreviousPage: boolean;
}

export interface UsersResponse {
  success: boolean;
  data: User[];
  pagination: PaginationInfo;
}

export interface CountResponse {
  success: boolean;
  data: number;
}

export const userApi = api.injectEndpoints({
  endpoints: (builder) => ({
    getUsers: builder.query<UsersResponse, { page: number; pageSize: number }>({
      query: ({ page, pageSize }) => `api/users?page=${page}&pageSize=${pageSize}`,
      providesTags: (result) =>
        result
          ? [
              ...result.data.map(({ id }) => ({ type: 'User' as const, id })),
              { type: 'User', id: 'LIST' },
            ]
          : [{ type: 'User', id: 'LIST' }],
    }),
    getUsersCount: builder.query<CountResponse, void>({
      query: () => 'api/users/count',
      providesTags: [{ type: 'User', id: 'COUNT' }],
    }),
    getLatestUsers: builder.query<UsersResponse, void>({
      query: () => 'api/users/latest',
      providesTags: (result) =>
        result
          ? [
              ...result.data.map(({ id }) => ({ type: 'User' as const, id })),
              { type: 'User', id: 'LATEST' },
            ]
          : [{ type: 'User', id: 'LATEST' }],
    }),
  }),
});

export const { useGetUsersQuery, useGetUsersCountQuery, useGetLatestUsersQuery } = userApi;
