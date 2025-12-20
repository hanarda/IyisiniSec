import { useState } from "react";
import { 
  useGetDietaryPreferencesQuery,
  useDeleteDietaryPreferenceMutation,
  DietaryPreferenceType
} from "../app/preferencesApi";
import type { DietaryPreferenceDto } from "../app/preferencesApi";
import DietaryPreferenceModal from "../components/preferences/DietaryPreferenceModal";

const DietaryPreferencesPage = () => {
  const [openModal, setOpenModal] = useState(false);
  const [selectedPreference, setSelectedPreference] = useState<DietaryPreferenceDto | null>(null);

  const { data: response, isLoading, error } = useGetDietaryPreferencesQuery();
  const [deletePreference] = useDeleteDietaryPreferenceMutation();

  const handleEdit = (preference: DietaryPreferenceDto) => {
    setSelectedPreference(preference);
    setOpenModal(true);
  };

  const handleAddNew = () => {
    setSelectedPreference(null);
    setOpenModal(true);
  };

  const handleDelete = async (id: string) => {
    if (confirm("Bu tercihi silmek istediğinizden emin misiniz?")) {
      try {
        await deletePreference(id).unwrap();
      } catch (err) {
        alert("Silme işlemi sırasında bir hata oluştu.");
      }
    }
  };

  const preferences = response || [];

  return (
    <div className="space-y-6">
      {/* Page Header */}
      <div className="mb-8">
        <h1 className="text-3xl font-semibold text-text">Diyet Tercihleri</h1>
        <p className="text-text/60 mt-1">Kullanıcıların seçebileceği hastalık ve yaşam tarzı tercihlerini yönetin.</p>
      </div>

      {/* Main Card */}
      <div className="bg-white rounded-lg shadow-sm border border-primary/10 overflow-hidden">
        {/* Card Header */}
        <div className="px-6 py-4 border-b border-primary/10 flex items-center justify-between">
          <div>
            <h2 className="text-xl font-semibold text-text">Tüm Tercihler</h2>
            <p className="text-sm text-text/60 mt-1">
              {isLoading ? "Yükleniyor..." : `${preferences.length} tercih bulundu`}
            </p>
          </div>
          <button
            className="px-4 py-2 bg-[#52796F] text-white rounded-md hover:bg-[#3d5a52] transition-colors shadow-sm font-medium"
            onClick={handleAddNew}
          >
            + Tercih Ekle
          </button>
        </div>

        {/* Loading State */}
        {isLoading && (
          <div className="flex items-center justify-center py-12">
            <div className="flex flex-col items-center gap-3">
              <div className="w-10 h-10 border-4 border-primary/30 border-t-primary rounded-full animate-spin"></div>
              <p className="text-sm text-text/60">Yükleniyor...</p>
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
                  <h3 className="text-sm font-medium text-red-800">Hata</h3>
                  <p className="text-sm text-red-700 mt-1">
                    Tercihler yüklenirken bir hata oluştu.
                  </p>
                </div>
              </div>
            </div>
          </div>
        )}

        {/* Table */}
        {!isLoading && !error && (
          <div className="overflow-x-auto">
            <table className="w-full">
              <thead className="bg-neutral/50">
                <tr>
                  <th className="px-6 py-3 text-left text-xs font-medium text-text/70 uppercase tracking-wider">Tür</th>
                  <th className="px-6 py-3 text-left text-xs font-medium text-text/70 uppercase tracking-wider">Ad</th>
                  <th className="px-6 py-3 text-left text-xs font-medium text-text/70 uppercase tracking-wider">Açıklama</th>
                  <th className="px-6 py-3 text-left text-xs font-medium text-text/70 uppercase tracking-wider text-right">İşlemler</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-primary/10">
                {preferences.length === 0 ? (
                  <tr>
                    <td colSpan={4} className="px-6 py-12 text-center text-sm text-text/60">
                      Henüz tercih bulunmuyor.
                    </td>
                  </tr>
                ) : (
                  preferences.map((row: DietaryPreferenceDto) => (
                    <tr key={row.id} className="hover:bg-neutral/30 transition-colors">
                      <td className="px-6 py-4 whitespace-nowrap">
                        <span className={`px-2 py-1 rounded-full text-xs font-medium ${
                          row.type === DietaryPreferenceType.Disease 
                            ? "bg-red-100 text-red-700" 
                            : "bg-green-100 text-green-700"
                        }`}>
                          {row.type === DietaryPreferenceType.Disease ? "Hastalık" : "Yaşam Tarzı"}
                        </span>
                      </td>
                      <td className="px-6 py-4 whitespace-nowrap">
                        <div className="text-sm font-medium text-text">{row.name}</div>
                      </td>
                      <td className="px-6 py-4">
                        <div className="text-sm text-text/70 truncate max-w-xs">{row.description || "-"}</div>
                      </td>
                      <td className="px-6 py-4 whitespace-nowrap text-right text-sm">
                        <div className="flex items-center justify-end gap-2">
                          <button
                            onClick={() => handleEdit(row)}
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
        )}
      </div>

      <DietaryPreferenceModal 
         open={openModal} 
         onClose={() => setOpenModal(false)} 
         preference={selectedPreference}
      />
    </div>
  );
};

export default DietaryPreferencesPage;
