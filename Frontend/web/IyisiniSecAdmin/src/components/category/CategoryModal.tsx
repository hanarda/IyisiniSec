import React, { useState } from "react";
import { useCreateCategoryMutation } from "../../app/categoryApi";

type Props = {
  open: boolean;
  onClose: () => void;
};

const CategoryModal: React.FC<Props> = ({ open, onClose }) => {
  const [name, setName] = useState("");
  const [parentId, setParentId] = useState("");
  const [imageFile, setImageFile] = useState<File | null>(null);
  const [imagePreview, setImagePreview] = useState<string | null>(null);
  const [createCategory, { isLoading, error }] = useCreateCategoryMutation();

  if (!open) return null;

  const handleImageChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    if (file) {
      setImageFile(file);
      // Create preview
      const reader = new FileReader();
      reader.onloadend = () => {
        setImagePreview(reader.result as string);
      };
      reader.readAsDataURL(file);
    }
  };

  const handleRemoveImage = () => {
    setImageFile(null);
    setImagePreview(null);
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    try {
      const formData = new FormData();
      formData.append('categoryName', name);
      
      if (parentId) {
        formData.append('parentId', parentId);
      }
      
      if (imageFile && !parentId) {
        formData.append('imageFile', imageFile);
      }

      await createCategory(formData).unwrap();
      
      // Reset form
      setName("");
      setParentId("");
      setImageFile(null);
      setImagePreview(null);
      onClose();
    } catch (err: any) {
      // RTK Query hataları zaten error objesinde tutulur
    }
  };

  const errorMessage = error ? (error as any).data?.message || "Bir hata oluştu" : null;

  // Ana kategori mi kontrol et (parentId yoksa ana kategori)
  const isMainCategory = !parentId;

  return (
    <div
      className="fixed inset-0 z-50 flex justify-center items-center bg-black/30 transition-opacity duration-200 animate-fade-in"
      onClick={onClose}
    >
      <div
        className="bg-white rounded-lg p-6 w-full max-w-md shadow-lg animate-modal-in relative border border-primary/10 max-h-[90vh] overflow-y-auto"
        onClick={e => e.stopPropagation()}
      >
        {/* Close Button */}
        <button
          onClick={onClose}
          className="absolute top-4 right-4 p-1 text-text/50 hover:text-text hover:bg-neutral/50 rounded-md transition-colors"
          aria-label="Close"
        >
          <svg className="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M6 18L18 6M6 6l12 12" />
          </svg>
        </button>

        <h3 className="text-xl font-semibold mb-6 text-text">Yeni Kategori Ekle</h3>
        
        <form onSubmit={handleSubmit} className="space-y-4">
          <div>
            <label className="block mb-2">
              <span className="text-sm font-medium text-text">Kategori Adı</span>
              <input
                type="text"
                className="mt-1 block w-full px-3 py-2 border border-primary/20 rounded-md focus:outline-none focus:ring-2 focus:ring-[#52796F] focus:border-transparent transition-colors"
                required
                value={name}
                onChange={e => setName(e.target.value)}
                placeholder="Kategori adını girin"
              />
            </label>
          </div>

          <div>
            <label className="block mb-2">
              <span className="text-sm font-medium text-text">
                Üst Kategori ID <span className="text-text/50 font-normal">(isteğe bağlı)</span>
              </span>
              <input
                type="text"
                className="mt-1 block w-full px-3 py-2 border border-primary/20 rounded-md focus:outline-none focus:ring-2 focus:ring-[#52796F] focus:border-transparent transition-colors"
                value={parentId}
                onChange={e => setParentId(e.target.value)}
                placeholder="Üst kategori ID (boş bırakın = ana kategori)"
              />
            </label>
            {isMainCategory && (
              <p className="mt-1 text-xs text-primary">
                ℹ️ Bu bir ana kategori olacak, görsel ekleyebilirsiniz
              </p>
            )}
          </div>

          {/* Görsel Yükleme - Sadece Ana Kategoriler İçin */}
          {isMainCategory && (
            <div>
              <label className="block mb-2">
                <span className="text-sm font-medium text-text">
                  Kategori Görseli <span className="text-text/50 font-normal">(isteğe bağlı)</span>
                </span>
                
                {!imagePreview ? (
                  <div className="mt-2">
                    <label className="flex flex-col items-center justify-center w-full h-32 border-2 border-primary/20 border-dashed rounded-lg cursor-pointer hover:bg-neutral/30 transition-colors">
                      <div className="flex flex-col items-center justify-center pt-5 pb-6">
                        <svg className="w-8 h-8 mb-2 text-primary" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                          <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M7 16a4 4 0 01-.88-7.903A5 5 0 1115.9 6L16 6a5 5 0 011 9.9M15 13l-3-3m0 0l-3 3m3-3v12" />
                        </svg>
                        <p className="mb-2 text-sm text-text/70">
                          <span className="font-semibold">Tıklayın</span> veya sürükleyin
                        </p>
                        <p className="text-xs text-text/50">PNG, JPG, WEBP (MAX. 5MB)</p>
                      </div>
                      <input
                        type="file"
                        className="hidden"
                        accept="image/png,image/jpeg,image/jpg,image/webp"
                        onChange={handleImageChange}
                      />
                    </label>
                  </div>
                ) : (
                  <div className="mt-2 relative">
                    <img
                      src={imagePreview}
                      alt="Preview"
                      className="w-full h-48 object-cover rounded-lg border border-primary/20"
                    />
                    <button
                      type="button"
                      onClick={handleRemoveImage}
                      className="absolute top-2 right-2 p-2 bg-red-500 text-white rounded-full hover:bg-red-600 transition-colors shadow-lg"
                      title="Görseli Kaldır"
                    >
                      <svg className="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                        <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M6 18L18 6M6 6l12 12" />
                      </svg>
                    </button>
                    <div className="mt-2 text-xs text-text/60">
                      {imageFile?.name} ({(imageFile?.size! / 1024).toFixed(2)} KB)
                    </div>
                  </div>
                )}
              </label>
            </div>
          )}

          {errorMessage && (
            <div className="bg-red-50 border border-red-200 text-red-700 px-4 py-3 rounded-md text-sm">
              {errorMessage}
            </div>
          )}

          <div className="flex justify-end gap-3 mt-6 pt-4 border-t border-primary/10">
            <button
              type="button"
              className="px-4 py-2 bg-neutral/50 text-text rounded-md hover:bg-neutral/70 transition-colors font-medium"
              onClick={onClose}
              disabled={isLoading}
            >
              İptal
            </button>
            <button
              type="submit"
              className="px-4 py-2 bg-[#52796F] text-white rounded-md hover:bg-[#3d5a52] transition-colors shadow-sm font-medium disabled:opacity-50 disabled:cursor-not-allowed"
              disabled={isLoading}
            >
              {isLoading ? "Kaydediliyor..." : "Kaydet"}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
};

export default CategoryModal;
