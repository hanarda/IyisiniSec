import { useState } from "react";
import { useGetUsersQuery, useGetUsersCountQuery } from "../app/userApi";

const UsersPage = () => {
  const [currentPage, setCurrentPage] = useState(1);
  const pageSize = 10;

  const { data: usersData, isLoading: isUsersLoading, error: usersError } = useGetUsersQuery({ 
    page: currentPage, 
    pageSize 
  });
  const { data: countData, isLoading: isCountLoading } = useGetUsersCountQuery();

  if (isUsersLoading || isCountLoading) {
    return (
      <div className="flex items-center justify-center h-64">
        <div className="flex items-center gap-3 text-text/60">
          <svg className="animate-spin h-5 w-5" viewBox="0 0 24 24">
            <circle className="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" strokeWidth="4" fill="none" />
            <path className="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4zm2 5.291A7.962 7.962 0 014 12H0c0 3.042 1.135 5.824 3 7.938l3-2.647z" />
          </svg>
          Yükleniyor...
        </div>
      </div>
    );
  }

  if (usersError) {
    return (
      <div className="bg-red-50 border border-red-200 text-red-700 px-4 py-3 rounded-lg">
        Kullanıcılar yüklenirken bir hata oluştu.
      </div>
    );
  }

  const users = usersData?.data || [];
  const pagination = usersData?.pagination;
  const totalCount = countData?.data || 0;

  return (
    <div className="space-y-6">
      {/* Page Header */}
      <div>
        <div className="flex items-center gap-4">
          <h1 className="text-3xl font-semibold text-text">Kullanıcı Yönetimi</h1>
          <div className="flex items-center gap-2 px-3 py-1 bg-primary/10 text-primary rounded-full border border-primary/20 shadow-sm">
            <svg className="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M17 20h5v-2a3 3 0 00-5.356-1.857M17 20H7m10 0v-2c0-.656-.126-1.283-.356-1.857M7 20H2v-2a3 3 0 015.356-1.857M7 20v-2c0-.656.126-1.283.356-1.857m0 0a5.002 5.002 0 019.288 0M15 7a3 3 0 11-6 0 3 3 0 016 0zm6 3a2 2 0 11-4 0 2 2 0 014 0zM7 10a2 2 0 11-4 0 2 2 0 014 0z" />
            </svg>
            <span className="text-sm font-bold italic">{totalCount}</span>
          </div>
        </div>
        <p className="text-text/60 mt-2">Sistemdeki kullanıcıları görüntüleyin ve yönetin.</p>
      </div>

      {/* Users Table Card */}
      <div className="bg-white rounded-lg shadow-sm border border-primary/10 overflow-hidden">
        <div className="px-6 py-4 border-b border-primary/10 flex items-center justify-between">
          <h2 className="text-xl font-semibold text-text">Kullanıcı Listesi</h2>
          <span className="text-sm text-text/60">
            {pagination?.totalCount || 0} kullanıcıdan {users.length} tanesi gösteriliyor
          </span>
        </div>

        <div className="overflow-x-auto">
          <table className="w-full">
            <thead className="bg-neutral/50">
              <tr>
                <th className="px-6 py-3 text-left text-xs font-medium text-text/70 uppercase tracking-wider">
                  ID
                </th>
                <th className="px-6 py-3 text-left text-xs font-medium text-text/70 uppercase tracking-wider">
                  Ad
                </th>
                <th className="px-6 py-3 text-left text-xs font-medium text-text/70 uppercase tracking-wider">
                  Soyad
                </th>
                <th className="px-6 py-3 text-left text-xs font-medium text-text/70 uppercase tracking-wider">
                  Kullanıcı Adı
                </th>
                <th className="px-6 py-3 text-left text-xs font-medium text-text/70 uppercase tracking-wider">
                  E-Posta
                </th>
                <th className="px-6 py-3 text-left text-xs font-medium text-text/70 uppercase tracking-wider">
                  E-Posta Doğrulama
                </th>
                <th className="px-6 py-3 text-left text-xs font-medium text-text/70 uppercase tracking-wider">
                  Durum
                </th>
              </tr>
            </thead>
            <tbody className="divide-y divide-primary/10">
              {users.length > 0 ? (
                users.map((user) => (
                  <tr key={user.id} className="hover:bg-neutral/30 transition-colors">
                    <td className="px-6 py-4 whitespace-nowrap text-sm font-mono text-text/60">
                      {user.id.substring(0, 8)}...
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap">
                      <div className="text-sm text-text">{user.firstName}</div>
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap">
                      <div className="text-sm text-text">{user.lastName}</div>
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap">
                      <div className="text-sm font-medium text-text">
                        {/* Backend casing check: userName vs username */}
                        {user.userName || (user as any).username || '-'}
                      </div>
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap text-sm text-text/70">
                      {user.email}
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap">
                      <div className="flex items-center">
                        {user.emailVerified ? (
                          <span className="flex items-center text-green-600 text-xs font-medium">
                            <svg className="w-4 h-4 mr-1" fill="currentColor" viewBox="0 0 20 20">
                              <path fillRule="evenodd" d="M10 18a8 8 0 100-16 8 8 0 000 16zm3.707-9.293a1 1 0 00-1.414-1.414L9 10.586 7.707 9.293a1 1 0 00-1.414 1.414l2 2a1 1 0 001.414 0l4-4z" clipRule="evenodd" />
                            </svg>
                            Doğrulandı
                          </span>
                        ) : (
                          <span className="flex items-center text-yellow-600 text-xs font-medium">
                            <svg className="w-4 h-4 mr-1" fill="currentColor" viewBox="0 0 20 20">
                              <path fillRule="evenodd" d="M8.257 3.099c.765-1.36 2.722-1.36 3.486 0l5.58 9.92c.75 1.334-.213 2.98-1.742 2.98H4.42c-1.53 0-2.493-1.646-1.743-2.98l5.58-9.92zM11 13a1 1 0 11-2 0 1 1 0 012 0zm-1-8a1 1 0 00-1 1v3a1 1 0 002 0V6a1 1 0 00-1-1z" clipRule="evenodd" />
                            </svg>
                            Bekliyor
                          </span>
                        )}
                      </div>
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap">
                      <span className="px-3 py-1 inline-flex text-xs leading-5 font-semibold rounded-full bg-[#52796F]/20 text-[#52796F]">
                        Aktif
                      </span>
                    </td>
                  </tr>
                ))
              ) : (
                <tr>
                  <td colSpan={7} className="px-6 py-8 text-center text-text/40">
                    Henüz kullanıcı bulunmuyor.
                  </td>
                </tr>
              )}
            </tbody>
          </table>
        </div>

        {/* Pagination */}
        {pagination && pagination.totalPages > 1 && (
          <div className="px-6 py-4 border-t border-primary/10 flex items-center justify-between bg-neutral/5">
            <div className="text-sm text-text/60">
              Sayfa {pagination.currentPage} / {pagination.totalPages}
            </div>
            <div className="flex gap-2">
              <button
                onClick={() => setCurrentPage(p => Math.max(1, p - 1))}
                disabled={!pagination.hasPreviousPage}
                className="px-3 py-1 text-sm border border-primary/20 rounded hover:bg-white disabled:opacity-50 disabled:cursor-not-allowed transition-colors"
              >
                Önceki
              </button>
              <button
                onClick={() => setCurrentPage(p => p + 1)}
                disabled={!pagination.hasNextPage}
                className="px-3 py-1 text-sm border border-primary/20 rounded hover:bg-white disabled:opacity-50 disabled:cursor-not-allowed transition-colors"
              >
                Sonraki
              </button>
            </div>
          </div>
        )}
      </div>
    </div>
  );
};

export default UsersPage;
