import { useState } from "react";
import BrandModal from "../components/brand/BrandModal";
import { useGetBrandsQuery } from "../app/brandApi";

const BrandsPage = () => {
  const [openModal, setOpenModal] = useState(false);
  const [page, setPage] = useState(1);
  const [pageSize] = useState(10);

  // Fetch brands from API with server-side pagination
  const { data: brands, isLoading, error } = useGetBrandsQuery({
    currentPage: page,
    size: pageSize,
  });

  // Backend returns Brand[] directly for the current page
  const displayBrands = brands || [];
  
  // For pagination display - backend handles pagination, we just show current page
  // Note: We don't have total count from backend, so we estimate based on results
  const hasNextPage = displayBrands.length === pageSize;
  const hasPrevPage = page > 1;


  const handleDelete = (id: string | number) => {
    if (confirm("Bu markayı silmek istediğinizden emin misiniz?")) {
      // TODO: Implement delete API call
      console.log("Delete brand:", id);
    }
  };

  return (
    <div className="space-y-6">
      {/* Page Header */}
      <div className="mb-8">
        <h1 className="text-3xl font-semibold text-text">Markalar</h1>
        <p className="text-text/60 mt-1">Ürün markalarını yönetin ve düzenleyin.</p>
      </div>

      {/* Main Card */}
      <div className="bg-white rounded-lg shadow-sm border border-primary/10 overflow-hidden">
        {/* Card Header */}
        <div className="px-6 py-4 border-b border-primary/10 flex items-center justify-between">
          <div>
            <h2 className="text-xl font-semibold text-text">Tüm Markalar</h2>
            <p className="text-sm text-text/60 mt-1">
              {isLoading ? "Yükleniyor..." : `Sayfa ${page} - ${displayBrands.length} marka gösteriliyor`}
            </p>
          </div>
          <button
            className="px-4 py-2 bg-[#52796F] text-white rounded-md hover:bg-[#3d5a52] transition-colors shadow-sm font-medium"
            onClick={() => setOpenModal(true)}
          >
            + Marka Ekle
          </button>
        </div>

        {/* Loading State */}
        {isLoading && (
          <div className="flex items-center justify-center py-12">
            <div className="flex flex-col items-center gap-3">
              <div className="w-10 h-10 border-4 border-primary/30 border-t-primary rounded-full animate-spin"></div>
              <p className="text-sm text-text/60">Markalar yükleniyor...</p>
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
                    Markalar yüklenirken bir hata oluştu. Lütfen daha sonra tekrar deneyin.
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
                      Marka Adı
                    </th>
                    <th className="px-6 py-3 text-left text-xs font-medium text-text/70 uppercase tracking-wider">
                      İşlemler
                    </th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-primary/10">
                  {displayBrands.length === 0 ? (
                    <tr>
                      <td colSpan={3} className="px-6 py-12 text-center text-sm text-text/60">
                        Henüz marka bulunmuyor. Yeni marka eklemek için yukarıdaki butonu kullanın.
                      </td>
                    </tr>
                  ) : (
                    displayBrands.map((row) => (
                      <tr key={row.id} className="hover:bg-neutral/30 transition-colors">
                        <td className="px-6 py-4 whitespace-nowrap text-sm text-text/80">
                          {row.id}
                        </td>
                        <td className="px-6 py-4 whitespace-nowrap">
                          <div className="text-sm font-medium text-text">{row.brandName}</div>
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
            {displayBrands.length > 0 && (
              <div className="px-6 py-4 border-t border-primary/10 bg-neutral/30 flex justify-between items-center">
                <div className="text-sm text-text/60">
                  Sayfa {page} {hasNextPage ? '' : '(Son sayfa)'}
                </div>
                <div className="flex gap-2">
                  <button
                    disabled={!hasPrevPage}
                    className="px-4 py-2 bg-white border border-primary/20 rounded-md text-sm font-medium text-text hover:bg-neutral/50 disabled:opacity-50 disabled:cursor-not-allowed transition-colors"
                    onClick={() => setPage((p) => Math.max(p - 1, 1))}
                  >
                    Geri
                  </button>
                  <button
                    disabled={!hasNextPage}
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

      <BrandModal open={openModal} onClose={() => setOpenModal(false)} />
    </div>
  );
};

export default BrandsPage;
