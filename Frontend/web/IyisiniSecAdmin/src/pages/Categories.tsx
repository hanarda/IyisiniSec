import React, { useState } from "react";
import CategoryModal from "../components/category/CategoryModal";
import { useGetCategoriesQuery } from "../app/categoryApi";

const CategoriesPage = () => {
  const [openModal, setOpenModal] = useState(false);
  const [page, setPage] = useState(1);
  const [pageSize] = useState(10);

  // Fetch categories from API
  const { data: categories, isLoading, error } = useGetCategoriesQuery();

  // Client-side pagination
  const paginatedData = categories?.slice((page - 1) * pageSize, page * pageSize) || [];
  const totalPages = Math.ceil((categories?.length || 0) / pageSize);

  const handleDelete = (id: string | number) => {
    if (confirm("Bu kategoriyi silmek istediğinizden emin misiniz?")) {
      // TODO: Implement delete API call
      console.log("Delete category:", id);
    }
  };

  return (
    <div className="space-y-6">
      {/* Page Header */}
      <div className="mb-8">
        <h1 className="text-3xl font-semibold text-text">Kategoriler</h1>
        <p className="text-text/60 mt-1">Ürün kategorilerini yönetin ve düzenleyin.</p>
      </div>

      {/* Main Card */}
      <div className="bg-white rounded-lg shadow-sm border border-primary/10 overflow-hidden">
        {/* Card Header */}
        <div className="px-6 py-4 border-b border-primary/10 flex items-center justify-between">
          <div>
            <h2 className="text-xl font-semibold text-text">Tüm Kategoriler</h2>
            <p className="text-sm text-text/60 mt-1">
              {isLoading ? "Yükleniyor..." : `Toplam ${categories?.length || 0} kategori`}
            </p>
          </div>
          <button
            className="px-4 py-2 bg-[#52796F] text-white rounded-md hover:bg-[#3d5a52] transition-colors shadow-sm font-medium"
            onClick={() => setOpenModal(true)}
          >
            + Kategori Ekle
          </button>
        </div>

        {/* Loading State */}
        {isLoading && (
          <div className="flex items-center justify-center py-12">
            <div className="flex flex-col items-center gap-3">
              <div className="w-10 h-10 border-4 border-primary/30 border-t-primary rounded-full animate-spin"></div>
              <p className="text-sm text-text/60">Kategoriler yükleniyor...</p>
            </div>
          </div>
        )}

        {/* Error State */}
        {error && (
          <div className="px-6 py-12">
            <div className="bg-red-50 border border-red-200 rounded-lg p-4">
              <div className="flex items-start gap-3">
                <svg className="w-5 h-5 text-red-500 mt-0.5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M12 8v4m0 4h.01M21 12a9 9 0 11-18 0 9 9 0 0118 0z" />
                </svg>
                <div>
                  <h3 className="text-sm font-medium text-red-800">Veri Yükleme Hatası</h3>
                  <p className="text-sm text-red-700 mt-1">
                    Kategoriler yüklenirken bir hata oluştu. Lütfen daha sonra tekrar deneyin.
                  </p>
                </div>
              </div>
            </div>
          </div>
        )}

        {/* Table */}
        {!isLoading && !error && (
          <>
            <div className="overflow-x-auto">
              <table className="w-full">
                <thead className="bg-neutral/50">
                  <tr>
                    <th className="px-6 py-3 text-left text-xs font-medium text-text/70 uppercase tracking-wider">
                      ID
                    </th>
                    <th className="px-6 py-3 text-left text-xs font-medium text-text/70 uppercase tracking-wider">
                      Kategori Adı
                    </th>
                    <th className="px-6 py-3 text-left text-xs font-medium text-text/70 uppercase tracking-wider">
                      Üst Kategori
                    </th>
                    <th className="px-6 py-3 text-left text-xs font-medium text-text/70 uppercase tracking-wider">
                      Görsel
                    </th>
                    <th className="px-6 py-3 text-left text-xs font-medium text-text/70 uppercase tracking-wider">
                      İşlemler
                    </th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-primary/10">
                  {paginatedData.length === 0 ? (
                    <tr>
                      <td colSpan={5} className="px-6 py-12 text-center text-sm text-text/60">
                        Henüz kategori bulunmuyor. Yeni kategori eklemek için yukarıdaki butonu kullanın.
                      </td>
                    </tr>
                  ) : (
                    paginatedData.map((row) => (
                      <tr key={row.id} className="hover:bg-neutral/30 transition-colors">
                        <td className="px-6 py-4 whitespace-nowrap text-sm text-text/80">
                          {row.id}
                        </td>
                        <td className="px-6 py-4 whitespace-nowrap">
                          <div className="text-sm font-medium text-text">{row.categoryName}</div>
                        </td>
                        <td className="px-6 py-4 whitespace-nowrap text-sm text-text/70">
                          {row.parentId ? `#${row.parentId}` : "-"}
                        </td>
                        <td className="px-6 py-4 whitespace-nowrap">
                          {row.imageUrl ? (
                            <img
                              src={row.imageUrl}
                              alt="görsel"
                              className="w-10 h-10 object-cover rounded-md border border-primary/20"
                            />
                          ) : (
                            <span className="text-sm text-text/50">-</span>
                          )}
                        </td>
                        <td className="px-6 py-4 whitespace-nowrap text-sm">
                          <div className="flex items-center gap-2">
                            <button
                              className="p-2 text-primary hover:bg-primary/10 rounded-md transition-colors"
                              title="Düzenle"
                            >
                              <svg className="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                                <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M11 5H6a2 2 0 00-2 2v11a2 2 0 002 2h11a2 2 0 002-2v-5m-1.414-9.414a2 2 0 112.828 2.828L11.828 15H9v-2.828l8.586-8.586z" />
                              </svg>
                            </button>
                            <button
                              onClick={() => handleDelete(row.id)}
                              className="p-2 text-red-500 hover:bg-red-50 rounded-md transition-colors"
                              title="Sil"
                            >
                              <svg className="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                                <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M19 7l-.867 12.142A2 2 0 0116.138 21H7.862a2 2 0 01-1.995-1.858L5 7m5 4v6m4-6v6m1-10V4a1 1 0 00-1-1h-4a1 1 0 00-1 1v3M4 7h16" />
                              </svg>
                            </button>
                          </div>
                        </td>
                      </tr>
                    ))
                  )}
                </tbody>
              </table>
            </div>

            {/* Pagination */}
            {paginatedData.length > 0 && (
              <div className="px-6 py-4 border-t border-primary/10 bg-neutral/30 flex justify-between items-center">
                <div className="text-sm text-text/60">
                  Sayfa {page} / {totalPages || 1}
                </div>
                <div className="flex gap-2">
                  <button
                    disabled={page === 1}
                    className="px-4 py-2 bg-white border border-primary/20 rounded-md text-sm font-medium text-text hover:bg-neutral/50 disabled:opacity-50 disabled:cursor-not-allowed transition-colors"
                    onClick={() => setPage((p) => Math.max(p - 1, 1))}
                  >
                    Geri
                  </button>
                  <button
                    disabled={page >= totalPages}
                    className="px-4 py-2 bg-white border border-primary/20 rounded-md text-sm font-medium text-text hover:bg-neutral/50 disabled:opacity-50 disabled:cursor-not-allowed transition-colors"
                    onClick={() => setPage((p) => p + 1)}
                  >
                    İleri
                  </button>
                </div>
              </div>
            )}
          </>
        )}
      </div>

      <CategoryModal open={openModal} onClose={() => setOpenModal(false)} />
    </div>
  );
};

export default CategoriesPage;
