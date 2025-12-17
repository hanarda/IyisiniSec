import { api } from './api';

export interface LoginDto {
  Username: string;
  Password: string;
}

export interface KeycloakTokenResponse {
  access_token: string;
  expires_in: number;
  refresh_token: string;
  token_type: string;
}

export interface LoginResponse {
  success: boolean;
  message: string;
  data: KeycloakTokenResponse;
}

export interface RefreshTokenDto {
  RefreshToken: string;
}

export const authApi = api.injectEndpoints({
  endpoints: (builder) => ({
    loginAdminWeb: builder.mutation<LoginResponse, LoginDto>({
      query: (credentials) => ({
        url: 'api/auth/LoginAdminWeb',
        method: 'POST',
        body: credentials,
      }),
    }),
    logout: builder.mutation<void, RefreshTokenDto>({
      query: (data) => ({
        url: 'api/auth/Logout',
        method: 'POST',
        body: data,
      }),
    }),
  }),
});

export const { useLoginAdminWebMutation, useLogoutMutation } = authApi;
