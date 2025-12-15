import React, { useState } from 'react';
import { useUploadProductsCsvMutation } from '../app/productApi';

interface UploadedImage {
  file: File;
  preview: string;
  uploadedUrl?: string; // Backend'den dönecek URL
}

const BulkOperationsPage = () => {
  // CSV Files
  const [productCsv, setProductCsv] = useState<File | null>(null);
  const [brandCsv, setBrandCsv] = useState<File | null>(null);
  const [categoryCsv, setCategoryCsv] = useState<File | null>(null);

  // Images
  const [images, setImages] = useState<UploadedImage[]>([]);
  const [isUploading, setIsUploading] = useState(false);

  // API Mutation
  const [uploadProductsCsv, { isLoading: isUploadingCsv }] = useUploadProductsCsvMutation();

  // CSV Handlers
  const handleCsvChange = (
    e: React.ChangeEvent<HTMLInputElement>,
    setter: React.Dispatch<React.SetStateAction<File | null>>
  ) => {
    const file = e.target.files?.[0];
    if (file && file.type === 'text/csv') {
      setter(file);
    } else {
      alert('Lütfen geçerli bir CSV dosyası seçin');
    }
  };

  const removeCsv = (setter: React.Dispatch<React.SetStateAction<File | null>>) => {
    setter(null);
  };

  // Image Handlers
  const handleImageChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    const files = Array.from(e.target.files || []);
    const newImages: UploadedImage[] = files.map(file => ({
      file,
      preview: URL.createObjectURL(file),
    }));
    setImages(prev => [...prev, ...newImages]);
  };

  const removeImage = (index: number) => {
    setImages(prev => {
      const newImages = [...prev];
      URL.revokeObjectURL(newImages[index].preview);
      newImages.splice(index, 1);
      return newImages;
    });
  };

  const clearAllImages = () => {
    images.forEach(img => URL.revokeObjectURL(img.preview));
    setImages([]);
  };

  // Upload Images First (to get URLs for CSV)
  const handleUploadImages = async () => {
    if (images.length === 0) {
      alert('Lütfen en az bir görsel yükleyin');
      return;
    }

    setIsUploading(true);
    try {
      const formData = new FormData();
      images.forEach((img, index) => {
        formData.append('images', img.file);
      });

      // Backend'e görsel yükleme isteği
      const response = await fetch(`${import.meta.env.VITE_API_URL}upload/images`, {
        method: 'POST',
        body: formData,
      });

      if (!response.ok) throw new Error('Görsel yükleme başarısız');

      const data = await response.json();
      // Backend'den dönen URL'leri state'e kaydet
      const uploadedUrls = data.urls || []; // Backend'den gelen URL array'i
      
      setImages(prev => prev.map((img, index) => ({
        ...img,
        uploadedUrl: uploadedUrls[index]
      })));

      alert('Görseller başarıyla yüklendi!');
    } catch (error) {
      console.error('Upload error:', error);
      alert('Görsel yükleme sırasında hata oluştu');
    } finally {
      setIsUploading(false);
    }
  };

  // Submit Product CSV
  const handleSubmitAll = async () => {
    if (!productCsv && !brandCsv && !categoryCsv) {
      alert('Lütfen en az bir CSV dosyası yükleyin');
      return;
    }

    try {
      // Ürün CSV'si varsa yükle
      if (productCsv) {
        const formData = new FormData();
        formData.append('file', productCsv);

        const result = await uploadProductsCsv(formData).unwrap();
        alert(result.message || 'Ürün CSV dosyası başarıyla yüklendi ve işleme alındı!');
        setProductCsv(null);
      }

      // Brand ve Category CSV'leri için de benzer işlemler yapılabilir
      // Şu an sadece product için endpoint var
      if (brandCsv) {
        console.log('Brand CSV:', brandCsv);
        alert('Marka CSV yükleme henüz backend\'de implement edilmedi');
      }

      if (categoryCsv) {
        console.log('Category CSV:', categoryCsv);
        alert('Kategori CSV yükleme henüz backend\'de implement edilmedi');
      }

    } catch (error: any) {
      console.error('CSV Upload error:', error);
      alert(`CSV yükleme sırasında hata oluştu: ${error?.data?.message || error.message}`);
    }
  };

  // Download CSV Template
  const downloadTemplate = (type: 'product' | 'brand' | 'category') => {
    const templates = {
      product: 'barcode,productName,price,brandId,categoryId,imageUrl\n1234567890,Örnek Ürün,10.50,1,1,https://example.com/image.jpg',
      brand: 'brandName\nÖrnek Marka',
      category: 'categoryName,parentId,imageUrl\nÖrnek Kategori,,https://example.com/image.jpg'
    };

    const blob = new Blob([templates[type]], { type: 'text/csv' });
    const url = URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = `${type}_template.csv`;
    a.click();
    URL.revokeObjectURL(url);
  };

  return (
    <div className="space-y-6">
      {/* Page Header */}
      <div className="mb-8">
        <h1 className="text-3xl font-semibold text-text">Toplu İşlemler</h1>
        <p className="text-text/60 mt-1">CSV dosyaları ve görselleri toplu olarak yükleyin</p>
      </div>

      {/* CSV Upload Cards */}
      <div className="grid grid-cols-1 md:grid-cols-3 gap-6">
        {/* Product CSV */}
        <CsvUploadCard
          title="Toplu Ürün Ekle"
          file={productCsv}
          onFileChange={(e) => handleCsvChange(e, setProductCsv)}
          onRemove={() => removeCsv(setProductCsv)}
          onDownloadTemplate={() => downloadTemplate('product')}
          icon={
            <svg className="w-6 h-6" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M20 7l-8-4-8 4m16 0l-8 4m8-4v10l-8 4m0-10L4 7m8 4v10M4 7v10l8 4" />
            </svg>
          }
        />

        {/* Brand CSV */}
        <CsvUploadCard
          title="Toplu Marka Ekle"
          file={brandCsv}
          onFileChange={(e) => handleCsvChange(e, setBrandCsv)}
          onRemove={() => removeCsv(setBrandCsv)}
          onDownloadTemplate={() => downloadTemplate('brand')}
          icon={
            <svg className="w-6 h-6" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M7 7h.01M7 3h5c.512 0 1.024.195 1.414.586l7 7a2 2 0 010 2.828l-7 7a2 2 0 01-2.828 0l-7-7A1.994 1.994 0 013 12V7a4 4 0 014-4z" />
            </svg>
          }
        />

        {/* Category CSV */}
        <CsvUploadCard
          title="Toplu Kategori Ekle"
          file={categoryCsv}
          onFileChange={(e) => handleCsvChange(e, setCategoryCsv)}
          onRemove={() => removeCsv(setCategoryCsv)}
          onDownloadTemplate={() => downloadTemplate('category')}
          icon={
            <svg className="w-6 h-6" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M4 6a2 2 0 012-2h2a2 2 0 012 2v2a2 2 0 01-2 2H6a2 2 0 01-2-2V6zM14 6a2 2 0 012-2h2a2 2 0 012 2v2a2 2 0 01-2 2h-2a2 2 0 01-2-2V6zM4 16a2 2 0 012-2h2a2 2 0 012 2v2a2 2 0 01-2 2H6a2 2 0 01-2-2v-2zM14 16a2 2 0 012-2h2a2 2 0 012 2v2a2 2 0 01-2 2h-2a2 2 0 01-2-2v-2z" />
            </svg>
          }
        />
      </div>

      {/* Image Upload Card */}
      <div className="bg-white rounded-lg shadow-sm border border-primary/10 p-6">
        <div className="flex items-center justify-between mb-4">
          <div className="flex items-center gap-3">
            <div className="p-2 bg-primary/10 rounded-lg text-primary">
              <svg className="w-6 h-6" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M4 16l4.586-4.586a2 2 0 012.828 0L16 16m-2-2l1.586-1.586a2 2 0 012.828 0L20 14m-6-6h.01M6 20h12a2 2 0 002-2V6a2 2 0 00-2-2H6a2 2 0 00-2 2v12a2 2 0 002 2z" />
              </svg>
            </div>
            <div>
              <h3 className="text-lg font-semibold text-text">Görsel Yükleme</h3>
              <p className="text-sm text-text/60">Çoklu görsel yükleyin (CSV'lerde kullanılacak)</p>
            </div>
          </div>
          {images.length > 0 && (
            <div className="flex gap-2">
              <button
                onClick={handleUploadImages}
                disabled={isUploading || images.some(img => img.uploadedUrl)}
                className="px-4 py-2 bg-[#52796F] text-white rounded-md hover:bg-[#3d5a52] transition-colors text-sm font-medium disabled:opacity-50 disabled:cursor-not-allowed"
              >
                {isUploading ? 'Yükleniyor...' : 'Görselleri Yükle'}
              </button>
              <button
                onClick={clearAllImages}
                className="px-4 py-2 bg-red-50 text-red-600 rounded-md hover:bg-red-100 transition-colors text-sm font-medium"
              >
                Tümünü Temizle
              </button>
            </div>
          )}
        </div>

        {/* Upload Zone */}
        {images.length === 0 ? (
          <label className="flex flex-col items-center justify-center w-full h-48 border-2 border-primary/20 border-dashed rounded-lg cursor-pointer hover:bg-neutral/30 transition-colors">
            <div className="flex flex-col items-center justify-center pt-5 pb-6">
              <svg className="w-12 h-12 mb-3 text-primary" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M7 16a4 4 0 01-.88-7.903A5 5 0 1115.9 6L16 6a5 5 0 011 9.9M15 13l-3-3m0 0l-3 3m3-3v12" />
              </svg>
              <p className="mb-2 text-sm text-text/70">
                <span className="font-semibold">Tıklayın</span> veya görselleri sürükleyin
              </p>
              <p className="text-xs text-text/50">PNG, JPG, WEBP (Çoklu seçim yapabilirsiniz)</p>
            </div>
            <input
              type="file"
              className="hidden"
              accept="image/png,image/jpeg,image/jpg,image/webp"
              multiple
              onChange={handleImageChange}
            />
          </label>
        ) : (
          <>
            {/* Image Grid */}
            <div className="grid grid-cols-2 md:grid-cols-4 lg:grid-cols-6 gap-4 mb-4">
              {images.map((img, index) => (
                <div key={index} className="relative group">
                  <img
                    src={img.preview}
                    alt={img.file.name}
                    className="w-full h-32 object-cover rounded-lg border border-primary/20"
                  />
                  <button
                    onClick={() => removeImage(index)}
                    className="absolute top-1 right-1 p-1 bg-red-500 text-white rounded-full opacity-0 group-hover:opacity-100 transition-opacity shadow-lg"
                  >
                    <svg className="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                      <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M6 18L18 6M6 6l12 12" />
                    </svg>
                  </button>
                  <div className="mt-1 text-xs text-text/60 truncate">{img.file.name}</div>
                  <div className="text-xs text-text/50">{(img.file.size / 1024).toFixed(2)} KB</div>
                  {img.uploadedUrl && (
                    <div className="mt-1 flex items-center gap-1 text-xs text-green-600">
                      <svg className="w-3 h-3" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                        <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M5 13l4 4L19 7" />
                      </svg>
                      Yüklendi
                    </div>
                  )}
                </div>
              ))}
              {/* Add More Button */}
              <label className="flex flex-col items-center justify-center h-32 border-2 border-primary/20 border-dashed rounded-lg cursor-pointer hover:bg-neutral/30 transition-colors">
                <svg className="w-8 h-8 text-primary" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M12 4v16m8-8H4" />
                </svg>
                <span className="text-xs text-text/60 mt-1">Daha Fazla</span>
                <input
                  type="file"
                  className="hidden"
                  accept="image/png,image/jpeg,image/jpg,image/webp"
                  multiple
                  onChange={handleImageChange}
                />
              </label>
            </div>

            {/* Uploaded URLs List */}
            {images.some(img => img.uploadedUrl) && (
              <div className="mt-6 p-4 bg-neutral/20 rounded-lg border border-primary/10">
                <h4 className="text-sm font-semibold text-text mb-3 flex items-center gap-2">
                  <svg className="w-4 h-4 text-primary" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M13 16h-1v-4h-1m1-4h.01M21 12a9 9 0 11-18 0 9 9 0 0118 0z" />
                  </svg>
                  Yüklenen Görsel Yolları (CSV'de kullanabilirsiniz)
                </h4>
                <div className="space-y-2 max-h-48 overflow-y-auto">
                  {images.filter(img => img.uploadedUrl).map((img, index) => (
                    <div key={index} className="flex items-center gap-2 p-2 bg-white rounded border border-primary/10">
                      <span className="text-xs font-mono text-primary bg-primary/10 px-2 py-1 rounded">
                        {index + 1}
                      </span>
                      <code className="text-xs text-text/80 flex-1 font-mono break-all">
                        {img.uploadedUrl}
                      </code>
                      <button
                        onClick={() => {
                          navigator.clipboard.writeText(img.uploadedUrl!);
                          alert('URL kopyalandı!');
                        }}
                        className="p-1 text-primary hover:bg-primary/10 rounded transition-colors"
                        title="Kopyala"
                      >
                        <svg className="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                          <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M8 16H6a2 2 0 01-2-2V6a2 2 0 012-2h8a2 2 0 012 2v2m-6 12h8a2 2 0 002-2v-8a2 2 0 00-2-2h-8a2 2 0 00-2 2v8a2 2 0 002 2z" />
                        </svg>
                      </button>
                    </div>
                  ))}
                </div>
              </div>
            )}
          </>
        )}
      </div>

      {/* Submit Button */}
      <div className="flex justify-end">
        <button
          onClick={handleSubmitAll}
          disabled={(!productCsv && !brandCsv && !categoryCsv) || isUploadingCsv}
          className="px-6 py-3 bg-[#52796F] text-white rounded-md hover:bg-[#3d5a52] transition-colors shadow-sm font-medium disabled:opacity-50 disabled:cursor-not-allowed"
        >
          {isUploadingCsv ? 'Yükleniyor...' : 'Toplu İşlemi Başlat'}
        </button>
      </div>
    </div>
  );
};

// CSV Upload Card Component
interface CsvUploadCardProps {
  title: string;
  file: File | null;
  onFileChange: (e: React.ChangeEvent<HTMLInputElement>) => void;
  onRemove: () => void;
  onDownloadTemplate: () => void;
  icon: React.ReactNode;
}

const CsvUploadCard: React.FC<CsvUploadCardProps> = ({
  title,
  file,
  onFileChange,
  onRemove,
  onDownloadTemplate,
  icon,
}) => {
  return (
    <div className="bg-white rounded-lg shadow-sm border border-primary/10 p-6">
      <div className="flex items-center gap-3 mb-4">
        <div className="p-2 bg-primary/10 rounded-lg text-primary">
          {icon}
        </div>
        <h3 className="text-lg font-semibold text-text">{title}</h3>
      </div>

      {!file ? (
        <label className="flex flex-col items-center justify-center w-full h-32 border-2 border-primary/20 border-dashed rounded-lg cursor-pointer hover:bg-neutral/30 transition-colors">
          <svg className="w-8 h-8 mb-2 text-primary" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M7 16a4 4 0 01-.88-7.903A5 5 0 1115.9 6L16 6a5 5 0 011 9.9M15 13l-3-3m0 0l-3 3m3-3v12" />
          </svg>
          <p className="text-sm text-text/70 font-medium">CSV Dosyası Seçin</p>
          <p className="text-xs text-text/50 mt-1">.csv</p>
          <input
            type="file"
            className="hidden"
            accept=".csv"
            onChange={onFileChange}
          />
        </label>
      ) : (
        <div className="p-3 bg-neutral/20 rounded-lg border border-primary/10">
          <div className="flex items-center justify-between">
            <div className="flex items-center gap-2 flex-1 min-w-0">
              <svg className="w-5 h-5 text-primary flex-shrink-0" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M9 12h6m-6 4h6m2 5H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z" />
              </svg>
              <div className="min-w-0 flex-1">
                <p className="text-sm font-medium text-text truncate">{file.name}</p>
                <p className="text-xs text-text/50">{(file.size / 1024).toFixed(2)} KB</p>
              </div>
            </div>
            <button
              onClick={onRemove}
              className="p-1 text-red-500 hover:bg-red-50 rounded transition-colors flex-shrink-0"
            >
              <svg className="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M6 18L18 6M6 6l12 12" />
              </svg>
            </button>
          </div>
        </div>
      )}

      <button
        onClick={onDownloadTemplate}
        className="mt-4 w-full px-4 py-2 bg-neutral/50 text-text rounded-md hover:bg-neutral/70 transition-colors text-sm font-medium flex items-center justify-center gap-2"
      >
        <svg className="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
          <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M4 16v1a3 3 0 003 3h10a3 3 0 003-3v-1m-4-4l-4 4m0 0l-4-4m4 4V4" />
        </svg>
        CSV Şablonu İndir
      </button>
    </div>
  );
};

export default BulkOperationsPage;
