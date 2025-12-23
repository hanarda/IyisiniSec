import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useUploadProductsCsvMutation, useGetPendingProductsQuery, useRejectProductMutation, type Product } from '../app/productApi';

interface UploadedImage {
  file: File;
  preview: string;
  uploadedUrl?: string;
}

// Pending Product Row Component
const PendingProductRow: React.FC<{ 
  product: Product; 
  onEdit: (id: string) => void;
  onDelete: (id: string) => void;
  isDeleting: boolean;
}> = ({ product, onEdit, onDelete, isDeleting }) => {
  return (
    <tr className="hover:bg-neutral/30 transition-colors">
      <td className="px-4 py-3 whitespace-nowrap">
        <div className="text-sm font-medium text-text">{product.productName}</div>
      </td>
      <td className="px-4 py-3 whitespace-nowrap text-sm text-text/70">
        {product.brandId || '-'}
      </td>
      <td className="px-4 py-3 whitespace-nowrap text-sm text-text/70">
        {product.categoryId || '-'}
      </td>
      <td className="px-4 py-3 whitespace-nowrap">
        <span className="px-2.5 py-1 inline-flex text-xs leading-5 font-semibold rounded-full bg-amber-100 text-amber-700">
          Beklemede
        </span>
      </td>
      <td className="px-4 py-3 whitespace-nowrap text-sm">
        <div className="flex items-center gap-2">
          <button
            onClick={() => onEdit(product.id)}
            disabled={isDeleting}
            className="p-1.5 text-primary hover:bg-primary/10 rounded transition-colors disabled:opacity-50"
            title="Düzenle / İncele"
          >
            <div className="flex items-center gap-1">
              <svg className="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M11 5H6a2 2 0 00-2 2v11a2 2 0 002 2h11a2 2 0 002-2v-5m-1.414-9.414a2 2 0 112.828 2.828L11.828 15H9v-2.828l8.586-8.586z" />
              </svg>
              <span className="text-xs font-medium">İncele</span>
            </div>
          </button>
          <button
            onClick={() => onDelete(product.id)}
            disabled={isDeleting}
            className="p-1.5 text-red-500 hover:bg-red-50 rounded transition-colors disabled:opacity-50 flex items-center justify-center min-w-[32px]"
            title="Sil"
          >
            {isDeleting ? (
              <svg className="animate-spin h-4 w-4 text-red-500" xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24">
                <circle className="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" strokeWidth="4"></circle>
                <path className="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4zm2 5.291A7.962 7.962 0 014 12H0c0 3.042 1.135 5.824 3 7.938l3-2.647z"></path>
              </svg>
            ) : (
              <svg className="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M19 7l-.867 12.142A2 2 0 0116.138 21H7.862a2 2 0 01-1.995-1.858L5 7m5 4v6m4-6v6m1-10V4a1 1 0 00-1-1h-4a1 1 0 00-1 1v3M4 7h16" />
              </svg>
            )}
          </button>
        </div>
      </td>
    </tr>
  );
};

const BulkOperationsPage = () => {
  // CSV Files
  const [productCsv, setProductCsv] = useState<File | null>(null);
  const [brandCsv, setBrandCsv] = useState<File | null>(null);
  const [categoryCsv, setCategoryCsv] = useState<File | null>(null);

  // Images
  const [images, setImages] = useState<UploadedImage[]>([]);
  const [isUploading, setIsUploading] = useState(false);

  // Pending Products
  const [pendingPage, setPendingPage] = useState(1);
  const pendingSize = 10;
  const { data: pendingProducts = [], isLoading: isPendingLoading, refetch: refetchPending } = useGetPendingProductsQuery({ 
    currentPage: pendingPage, 
    size: pendingSize 
  });

  // API Mutation
  const [uploadProductsCsv, { isLoading: isUploadingCsv }] = useUploadProductsCsvMutation();
  const [rejectProduct, { isLoading: isRejecting, originalArgs: rejectingId }] = useRejectProductMutation();
  const navigate = useNavigate();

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

  // Upload Images
  const handleUploadImages = async () => {
    if (images.length === 0) {
      alert('Lütfen en az bir görsel yükleyin');
      return;
    }

    setIsUploading(true);
    try {
      const formData = new FormData();
      images.forEach((img) => {
        formData.append('images', img.file);
      });

      const response = await fetch(`${import.meta.env.VITE_API_URL}upload/images`, {
        method: 'POST',
        body: formData,
      });

      if (!response.ok) throw new Error('Görsel yükleme başarısız');

      const data = await response.json();
      const uploadedUrls = data.urls || [];
      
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
  const handleSubmitCsv = async (type: 'product' | 'brand' | 'category') => {
    const csvFile = type === 'product' ? productCsv : type === 'brand' ? brandCsv : categoryCsv;
    
    if (!csvFile) {
      alert('Lütfen bir CSV dosyası seçin');
      return;
    }

    try {
      if (type === 'product') {
        const formData = new FormData();
        formData.append('file', csvFile);
        const result = await uploadProductsCsv(formData).unwrap();
        alert(result.message || 'Ürün CSV dosyası başarıyla yüklendi!');
        setProductCsv(null);
        refetchPending();
      } else {
        alert(`${type === 'brand' ? 'Marka' : 'Kategori'} CSV yükleme henüz implement edilmedi`);
      }
    } catch (error: any) {
      console.error('CSV Upload error:', error);
      alert(`CSV yükleme hatası: ${error?.data?.message || error.message}`);
    }
  };

  // Download CSV Template
  const downloadTemplate = (type: 'product' | 'brand' | 'category') => {
    const templates = {
      product: 'productName,brandId,categoryId,weights,ingredients,nutritionFacts\nÖrnek Ürün,1,1,500g,"[]","{}"',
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

  // Edit Product (Review)
  const handleEditProduct = (id: string) => {
    navigate(`/products/review/${id}`);
  };

  // Delete Product
  const handleDeleteProduct = async (id: string) => {
    if (window.confirm('Bu ürünü silmek istediğinize emin misiniz?')) {
      try {
        await rejectProduct(id).unwrap();
        alert('Ürün başarıyla silindi');
        refetchPending();
      } catch (error: any) {
        console.error('Delete error:', error);
        alert(`Ürün silinirken bir hata oluştu: ${error?.data?.message || error.message}`);
      }
    }
  };

  return (
    <div className="space-y-6">
      {/* Page Header */}
      <div className="mb-6">
        <h1 className="text-3xl font-semibold text-text">Toplu İşlemler</h1>
        <p className="text-text/60 mt-1">CSV dosyaları yükleyin ve bekleyen ürünleri yönetin</p>
      </div>

      {/* CSV Upload Section - Compact Row */}
      <div className="bg-white rounded-lg shadow-sm border border-primary/10 p-4">
        <div className="flex items-center gap-3 mb-4">
          <div className="p-2 bg-primary/10 rounded-lg text-primary">
            <svg className="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M9 12h6m-6 4h6m2 5H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z" />
            </svg>
          </div>
          <h3 className="text-lg font-semibold text-text">CSV Yükleme</h3>
        </div>

        <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
          {/* Product CSV */}
          <div className="flex items-center gap-2 p-3 bg-neutral/30 rounded-lg">
            <svg className="w-5 h-5 text-primary flex-shrink-0" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M20 7l-8-4-8 4m16 0l-8 4m8-4v10l-8 4m0-10L4 7m8 4v10M4 7v10l8 4" />
            </svg>
            <div className="flex-1 min-w-0">
              <div className="text-xs font-medium text-text/70 mb-1">Ürün</div>
              {!productCsv ? (
                <label className="inline-flex items-center gap-1 text-xs text-primary cursor-pointer hover:underline">
                  <span>Dosya seç</span>
                  <input type="file" className="hidden" accept=".csv" onChange={(e) => handleCsvChange(e, setProductCsv)} />
                </label>
              ) : (
                <div className="flex items-center gap-1">
                  <span className="text-xs text-text truncate max-w-[80px]">{productCsv.name}</span>
                  <button onClick={() => removeCsv(setProductCsv)} className="text-red-500 hover:text-red-700">
                    <svg className="w-3 h-3" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                      <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M6 18L18 6M6 6l12 12" />
                    </svg>
                  </button>
                </div>
              )}
            </div>
            <div className="flex gap-1 flex-shrink-0">
              <button onClick={() => downloadTemplate('product')} className="p-1.5 text-text/50 hover:text-primary hover:bg-primary/10 rounded" title="Şablon">
                <svg className="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M4 16v1a3 3 0 003 3h10a3 3 0 003-3v-1m-4-4l-4 4m0 0l-4-4m4 4V4" />
                </svg>
              </button>
              {productCsv && (
                <button 
                  onClick={() => handleSubmitCsv('product')} 
                  disabled={isUploadingCsv}
                  className="p-1.5 text-white bg-[#52796F] hover:bg-[#3d5a52] rounded disabled:opacity-50"
                  title="Yükle"
                >
                  <svg className="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M7 16a4 4 0 01-.88-7.903A5 5 0 1115.9 6L16 6a5 5 0 011 9.9M15 13l-3-3m0 0l-3 3m3-3v12" />
                  </svg>
                </button>
              )}
            </div>
          </div>

          {/* Brand CSV */}
          <div className="flex items-center gap-2 p-3 bg-neutral/30 rounded-lg">
            <svg className="w-5 h-5 text-primary flex-shrink-0" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M7 7h.01M7 3h5c.512 0 1.024.195 1.414.586l7 7a2 2 0 010 2.828l-7 7a2 2 0 01-2.828 0l-7-7A1.994 1.994 0 013 12V7a4 4 0 014-4z" />
            </svg>
            <div className="flex-1 min-w-0">
              <div className="text-xs font-medium text-text/70 mb-1">Marka</div>
              {!brandCsv ? (
                <label className="inline-flex items-center gap-1 text-xs text-primary cursor-pointer hover:underline">
                  <span>Dosya seç</span>
                  <input type="file" className="hidden" accept=".csv" onChange={(e) => handleCsvChange(e, setBrandCsv)} />
                </label>
              ) : (
                <div className="flex items-center gap-1">
                  <span className="text-xs text-text truncate max-w-[80px]">{brandCsv.name}</span>
                  <button onClick={() => removeCsv(setBrandCsv)} className="text-red-500 hover:text-red-700">
                    <svg className="w-3 h-3" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                      <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M6 18L18 6M6 6l12 12" />
                    </svg>
                  </button>
                </div>
              )}
            </div>
            <div className="flex gap-1 flex-shrink-0">
              <button onClick={() => downloadTemplate('brand')} className="p-1.5 text-text/50 hover:text-primary hover:bg-primary/10 rounded" title="Şablon">
                <svg className="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M4 16v1a3 3 0 003 3h10a3 3 0 003-3v-1m-4-4l-4 4m0 0l-4-4m4 4V4" />
                </svg>
              </button>
              {brandCsv && (
                <button 
                  onClick={() => handleSubmitCsv('brand')} 
                  className="p-1.5 text-white bg-[#52796F] hover:bg-[#3d5a52] rounded"
                  title="Yükle"
                >
                  <svg className="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M7 16a4 4 0 01-.88-7.903A5 5 0 1115.9 6L16 6a5 5 0 011 9.9M15 13l-3-3m0 0l-3 3m3-3v12" />
                  </svg>
                </button>
              )}
            </div>
          </div>

          {/* Category CSV */}
          <div className="flex items-center gap-2 p-3 bg-neutral/30 rounded-lg">
            <svg className="w-5 h-5 text-primary flex-shrink-0" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M4 6a2 2 0 012-2h2a2 2 0 012 2v2a2 2 0 01-2 2H6a2 2 0 01-2-2V6zM14 6a2 2 0 012-2h2a2 2 0 012 2v2a2 2 0 01-2 2h-2a2 2 0 01-2-2V6zM4 16a2 2 0 012-2h2a2 2 0 012 2v2a2 2 0 01-2 2H6a2 2 0 01-2-2v-2zM14 16a2 2 0 012-2h2a2 2 0 012 2v2a2 2 0 01-2 2h-2a2 2 0 01-2-2v-2z" />
            </svg>
            <div className="flex-1 min-w-0">
              <div className="text-xs font-medium text-text/70 mb-1">Kategori</div>
              {!categoryCsv ? (
                <label className="inline-flex items-center gap-1 text-xs text-primary cursor-pointer hover:underline">
                  <span>Dosya seç</span>
                  <input type="file" className="hidden" accept=".csv" onChange={(e) => handleCsvChange(e, setCategoryCsv)} />
                </label>
              ) : (
                <div className="flex items-center gap-1">
                  <span className="text-xs text-text truncate max-w-[80px]">{categoryCsv.name}</span>
                  <button onClick={() => removeCsv(setCategoryCsv)} className="text-red-500 hover:text-red-700">
                    <svg className="w-3 h-3" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                      <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M6 18L18 6M6 6l12 12" />
                    </svg>
                  </button>
                </div>
              )}
            </div>
            <div className="flex gap-1 flex-shrink-0">
              <button onClick={() => downloadTemplate('category')} className="p-1.5 text-text/50 hover:text-primary hover:bg-primary/10 rounded" title="Şablon">
                <svg className="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M4 16v1a3 3 0 003 3h10a3 3 0 003-3v-1m-4-4l-4 4m0 0l-4-4m4 4V4" />
                </svg>
              </button>
              {categoryCsv && (
                <button 
                  onClick={() => handleSubmitCsv('category')} 
                  className="p-1.5 text-white bg-[#52796F] hover:bg-[#3d5a52] rounded"
                  title="Yükle"
                >
                  <svg className="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M7 16a4 4 0 01-.88-7.903A5 5 0 1115.9 6L16 6a5 5 0 011 9.9M15 13l-3-3m0 0l-3 3m3-3v12" />
                  </svg>
                </button>
              )}
            </div>
          </div>
        </div>
      </div>

      {/* Image Upload - Compact */}
      <div className="bg-white rounded-lg shadow-sm border border-primary/10 p-4">
        <div className="flex items-center justify-between mb-3">
          <div className="flex items-center gap-3">
            <div className="p-2 bg-primary/10 rounded-lg text-primary">
              <svg className="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M4 16l4.586-4.586a2 2 0 012.828 0L16 16m-2-2l1.586-1.586a2 2 0 012.828 0L20 14m-6-6h.01M6 20h12a2 2 0 002-2V6a2 2 0 00-2-2H6a2 2 0 00-2 2v12a2 2 0 002 2z" />
              </svg>
            </div>
            <div>
              <h3 className="text-sm font-semibold text-text">Görsel Yükleme</h3>
              <p className="text-xs text-text/50">{images.length} görsel seçildi</p>
            </div>
          </div>
          {images.length > 0 && (
            <div className="flex gap-2">
              <button
                onClick={handleUploadImages}
                disabled={isUploading || images.some(img => img.uploadedUrl)}
                className="px-3 py-1.5 bg-[#52796F] text-white rounded text-xs font-medium disabled:opacity-50"
              >
                {isUploading ? 'Yükleniyor...' : 'Yükle'}
              </button>
              <button onClick={clearAllImages} className="px-3 py-1.5 text-red-600 hover:bg-red-50 rounded text-xs font-medium">
                Temizle
              </button>
            </div>
          )}
        </div>

        <div className="flex items-center gap-2 overflow-x-auto pb-2">
          {images.map((img, index) => (
            <div key={index} className="relative group flex-shrink-0">
              <img src={img.preview} alt="" className="w-16 h-16 object-cover rounded border border-primary/20" />
              <button
                onClick={() => removeImage(index)}
                className="absolute -top-1 -right-1 p-0.5 bg-red-500 text-white rounded-full opacity-0 group-hover:opacity-100 transition-opacity"
              >
                <svg className="w-3 h-3" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M6 18L18 6M6 6l12 12" />
                </svg>
              </button>
              {img.uploadedUrl && (
                <div className="absolute bottom-0 left-0 right-0 bg-green-500 text-white text-center text-[8px] py-0.5">✓</div>
              )}
            </div>
          ))}
          <label className="flex-shrink-0 w-16 h-16 flex flex-col items-center justify-center border-2 border-dashed border-primary/30 rounded cursor-pointer hover:bg-neutral/30 transition-colors">
            <svg className="w-5 h-5 text-primary/60" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M12 4v16m8-8H4" />
            </svg>
            <span className="text-[10px] text-text/50">Ekle</span>
            <input type="file" className="hidden" accept="image/*" multiple onChange={handleImageChange} />
          </label>
        </div>
      </div>

      {/* Pending Products Section */}
      <div className="bg-white rounded-lg shadow-sm border border-primary/10 overflow-hidden">
        <div className="px-6 py-4 border-b border-primary/10 flex items-center justify-between">
          <div className="flex items-center gap-3">
            <div className="p-2 bg-amber-100 rounded-lg text-amber-600">
              <svg className="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M12 8v4l3 3m6-3a9 9 0 11-18 0 9 9 0 0118 0z" />
              </svg>
            </div>
            <div>
              <h3 className="text-lg font-semibold text-text">Bekleyen Ürünler</h3>
              <p className="text-sm text-text/60">Onay bekleyen ürünleri inceleyin</p>
            </div>
          </div>
          <div className="flex items-center gap-2">
            <span className="px-3 py-1 bg-amber-100 text-amber-700 text-sm font-medium rounded-full">
              {pendingProducts.length} ürün
            </span>
            <button
              onClick={() => refetchPending()}
              className="p-2 text-primary hover:bg-primary/10 rounded-lg transition-colors"
              title="Yenile"
            >
              <svg className="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M4 4v5h.582m15.356 2A8.001 8.001 0 004.582 9m0 0H9m11 11v-5h-.581m0 0a8.003 8.003 0 01-15.357-2m15.357 2H15" />
              </svg>
            </button>
          </div>
        </div>

        {isPendingLoading ? (
          <div className="flex items-center justify-center h-40">
            <div className="flex items-center gap-2 text-text/60">
              <svg className="animate-spin w-5 h-5" fill="none" viewBox="0 0 24 24">
                <circle className="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" strokeWidth="4" />
                <path className="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4zm2 5.291A7.962 7.962 0 014 12H0c0 3.042 1.135 5.824 3 7.938l3-2.647z" />
              </svg>
              Yükleniyor...
            </div>
          </div>
        ) : pendingProducts.length === 0 ? (
          <div className="flex flex-col items-center justify-center h-40 text-text/50">
            <svg className="w-10 h-10 mb-2" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={1.5} d="M9 12l2 2 4-4m6 2a9 9 0 11-18 0 9 9 0 0118 0z" />
            </svg>
            <p className="text-sm">Bekleyen ürün yok</p>
          </div>
        ) : (
          <>
            <div className="overflow-x-auto">
              <table className="w-full">
                <thead className="bg-neutral/50">
                  <tr>
                    <th className="px-4 py-3 text-left text-xs font-medium text-text/70 uppercase">Ürün Adı</th>
                    <th className="px-4 py-3 text-left text-xs font-medium text-text/70 uppercase">Marka</th>
                    <th className="px-4 py-3 text-left text-xs font-medium text-text/70 uppercase">Kategori</th>
                    <th className="px-4 py-3 text-left text-xs font-medium text-text/70 uppercase">Durum</th>
                    <th className="px-4 py-3 text-left text-xs font-medium text-text/70 uppercase">İşlemler</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-primary/10">
                  {pendingProducts.map((product) => (
                    <PendingProductRow 
                      key={product.id} 
                      product={product} 
                      onEdit={handleEditProduct}
                      onDelete={handleDeleteProduct}
                      isDeleting={isRejecting && rejectingId === product.id}
                    />
                  ))}
                </tbody>
              </table>
            </div>

            <div className="px-4 py-3 border-t border-primary/10 flex items-center justify-between bg-neutral/5">
              <span className="text-sm text-text/60">Sayfa {pendingPage}</span>
              <div className="flex gap-2">
                <button
                  onClick={() => setPendingPage(p => Math.max(1, p - 1))}
                  disabled={pendingPage === 1}
                  className="px-3 py-1 text-sm border border-primary/20 rounded hover:bg-white disabled:opacity-50"
                >
                  Önceki
                </button>
                <button
                  onClick={() => setPendingPage(p => p + 1)}
                  disabled={pendingProducts.length < pendingSize}
                  className="px-3 py-1 text-sm border border-primary/20 rounded hover:bg-white disabled:opacity-50"
                >
                  Sonraki
                </button>
              </div>
            </div>
          </>
        )}
      </div>
    </div>
  );
};

export default BulkOperationsPage;
