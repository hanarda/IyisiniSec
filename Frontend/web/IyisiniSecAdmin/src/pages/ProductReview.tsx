import React, { useState } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { 
  useGetProductByIdQuery, 
  useGetProductVariantsQuery, 
  useCreateProductVariantMutation,
  useApproveProductMutation,
  useRejectProductMutation,
  useUploadProductImageMutation
} from '../app/productApi';

const ProductReview: React.FC = () => {
  const { id } = useParams<{ id: string }>();
  const navigate = useNavigate();
  const [newBarcode, setNewBarcode] = useState('');
  const [newWeight, setNewWeight] = useState('');
  const [selectedFile, setSelectedFile] = useState<File | null>(null);
  const [preview, setPreview] = useState<string | null>(null);

  const { data: product, isLoading: isProductLoading } = useGetProductByIdQuery(id!);
  const { data: variants, isLoading: isVariantsLoading } = useGetProductVariantsQuery(id!);

  const [createVariant, { isLoading: isCreatingVariant }] = useCreateProductVariantMutation();
  const [approveProduct, { isLoading: isApproving }] = useApproveProductMutation();
  const [rejectProduct, { isLoading: isRejecting }] = useRejectProductMutation();
  const [uploadImage, { isLoading: isUploading }] = useUploadProductImageMutation();

  const brandName = product?.brandName || product?.brandId;
  const categoryName = product?.categoryName || product?.categoryId;

  const hasBarcode = (variants?.length || 0) > 0;
  const hasImages = (product?.imageUrls?.length || 0) > 0;
  const canApprove = hasBarcode && hasImages;

  const handleAddBarcode = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!newBarcode || !newWeight) return;
    try {
      await createVariant({
        productId: id!,
        barcode: newBarcode,
        weights: newWeight
      }).unwrap();
      setNewBarcode('');
      setNewWeight('');
    } catch (err) {
      alert('Barkod eklenirken hata oluştu');
    }
  };

  const handleFileChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    if (!file) return;

    // Size check (< 1MB)
    if (file.size > 1024 * 1024) {
      alert('Dosya boyutu 1MB\'dan küçük olmalıdır.');
      e.target.value = '';
      return;
    }

    // Aspect ratio check
    const img = new Image();
    img.src = URL.createObjectURL(file);
    img.onload = () => {
      const ratio = img.width / img.height;
      if (ratio < 0.8 || ratio > 1.25) {
        alert('Lütfen kare veya kareye yakın bir görsel yükleyin.');
        setSelectedFile(null);
        setPreview(null);
        e.target.value = '';
      } else {
        setSelectedFile(file);
        setPreview(URL.createObjectURL(file));
      }
    };
  };

  const handleRemoveFile = () => {
    setSelectedFile(null);
    if (preview) URL.revokeObjectURL(preview);
    setPreview(null);
  };

  const handleUploadImage = async () => {
    if (!selectedFile) return;
    try {
      await uploadImage({ id: id!, file: selectedFile }).unwrap();
      setSelectedFile(null);
      setPreview(null);
      alert('Görsel başarıyla yüklendi');
    } catch (err) {
      alert('Görsel yükleme sırasında hata oluştu');
    }
  };

  const handleApprove = async () => {
    if (!canApprove) return;
    try {
      await approveProduct(id!).unwrap();
      alert('Ürün başarıyla onaylandı');
      navigate('/bulk-operations');
    } catch (err) {
      alert('Onaylama sırasında hata oluştu');
    }
  };

  const handleReject = async () => {
    if (!window.confirm('Bu ürünü reddetmek ve silmek istediğinize emin misiniz?')) return;
    try {
      await rejectProduct(id!).unwrap();
      alert('Ürün reddedildi ve silindi');
      navigate('/bulk-operations');
    } catch (err) {
      alert('Reddetme sırasında hata oluştu');
    }
  };

  if (isProductLoading) return <div className="p-8">Yükleniyor...</div>;
  if (!product) return <div className="p-8">Ürün bulunamadı</div>;

  return (
    <div className="max-w-4xl mx-auto space-y-6 pb-20">
      {/* Header */}
      <div className="flex items-center justify-between">
        <div>
          <button 
            onClick={() => navigate(-1)}
            className="text-primary hover:underline text-sm mb-2 flex items-center gap-1"
          >
            ← Geri Dön
          </button>
          <h1 className="text-3xl font-bold text-text">{product.productName}</h1>
          <p className="text-text/60">Ürün İnceleme ve Onay</p>
        </div>
        <div className="flex gap-3">
          <button
            onClick={handleReject}
            disabled={isRejecting}
            className="px-6 py-2 bg-red-50 text-red-600 border border-red-200 rounded-lg font-medium hover:bg-red-100 transition-colors disabled:opacity-50"
          >
            Reddet
          </button>
          <button
            onClick={handleApprove}
            disabled={!canApprove || isApproving}
            className={`px-6 py-2 rounded-lg font-medium transition-colors border ${
              canApprove 
                ? 'bg-[#52796F] text-white border-[#52796F] hover:bg-[#3d5a52]' 
                : 'bg-neutral/50 text-text/40 border-neutral/20 cursor-not-allowed'
            }`}
          >
            {isApproving ? 'Onaylanıyor...' : 'Onayla'}
          </button>
        </div>
      </div>

      {!canApprove && (
        <div className="bg-amber-50 border border-amber-200 rounded-lg p-4 flex gap-3 text-amber-800 text-sm">
          <svg className="w-5 h-5 flex-shrink-0" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M12 9v2m0 4h.01m-6.938 4h13.856c1.54 0 2.502-1.667 1.732-3L13.732 4c-.77-1.333-2.694-1.333-3.464 0L3.34 16c-.77 1.333.192 3 1.732 3z" />
          </svg>
          <div>
            <p className="font-semibold">Onaylama İçin Gereksinimler:</p>
            <ul className="list-disc list-inside mt-1 opacity-90">
              {!hasBarcode && <li>En az bir barkod/varyant eklenmelidir.</li>}
              {!hasImages && <li>En az bir ürün görseli yüklenmelidir.</li>}
            </ul>
          </div>
        </div>
      )}

      <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
        {/* Basic Info */}
        <div className="bg-white rounded-xl shadow-sm border border-primary/10 p-6 space-y-4">
          <h3 className="text-lg font-semibold text-text border-b border-primary/5 pb-2">Temel Bilgiler</h3>
          <div className="grid grid-cols-2 gap-4 text-sm">
            <div>
              <p className="text-text/50">Marka</p>
              <p className="font-medium">{brandName}</p>
            </div>
            <div>
              <p className="text-text/50">Kategori</p>
              <p className="font-medium">{categoryName}</p>
            </div>
          </div>
          <div>
            <h4 className="text-sm font-semibold text-text mb-2">İçindekiler / Ingredients</h4>
            {(product.ingredients?.length ?? 0) > 0 ? (
              <div className="text-xs space-y-1 max-h-40 overflow-y-auto pr-2">
                {product.ingredients?.map((ing, idx) => (
                  <div key={idx} className="flex flex-col">
                    <span className="font-medium">• {ing.name} {ing.percentage ? `%${ing.percentage}` : ''} {ing.eCode ? `(E${ing.eCode})` : ''}</span>
                    {ing.subIngredients && ing.subIngredients.length > 0 && (
                      <span className="pl-4 text-text/50">
                        {ing.subIngredients.map(s => s.name).join(', ')}
                      </span>
                    )}
                  </div>
                ))}
              </div>
            ) : (
              <p className="text-xs text-text/40 italic">İçerik bilgisi girilmemiş</p>
            )}
          </div>
          
          <div className="pt-2 border-t border-primary/5">
            <h4 className="text-sm font-semibold text-text mb-2">Besin Değerleri / Nutrition Facts</h4>
            {product.nutritionFacts ? (
              <div className="grid grid-cols-2 gap-x-4 gap-y-1 text-[11px]">
                <div className="flex justify-between border-b border-primary/5 py-0.5">
                  <span className="text-text/50">Kalori</span>
                  <span className="font-medium">{product.nutritionFacts.calories} kcal</span>
                </div>
                <div className="flex justify-between border-b border-primary/5 py-0.5">
                  <span className="text-text/50">Yağ</span>
                  <span className="font-medium">{product.nutritionFacts.fat}g</span>
                </div>
                <div className="flex justify-between border-b border-primary/5 py-0.5">
                  <span className="text-text/50">Doymuş Yağ</span>
                  <span className="font-medium">{product.nutritionFacts.saturatedFat}g</span>
                </div>
                <div className="flex justify-between border-b border-primary/5 py-0.5">
                  <span className="text-text/50">Karbonhidrat</span>
                  <span className="font-medium">{product.nutritionFacts.carbohydrate}g</span>
                </div>
                <div className="flex justify-between border-b border-primary/5 py-0.5">
                  <span className="text-text/50">Şeker</span>
                  <span className="font-medium">{product.nutritionFacts.sugars}g</span>
                </div>
                <div className="flex justify-between border-b border-primary/5 py-0.5">
                  <span className="text-text/50">Protein</span>
                  <span className="font-medium">{product.nutritionFacts.protein}g</span>
                </div>
              </div>
            ) : (
              <p className="text-xs text-text/40 italic">Besin değeri bilgisi girilmemiş</p>
            )}
          </div>
        </div>

        {/* Barcodes Section */}
        <div className="bg-white rounded-xl shadow-sm border border-primary/10 p-6 space-y-4">
          <h3 className="text-lg font-semibold text-text border-b border-primary/5 pb-2">Barkodlar & Varyantlar</h3>
          <div className="space-y-2 max-h-40 overflow-y-auto">
            {isVariantsLoading ? <p className="text-xs text-text/50">Yükleniyor...</p> : 
             variants && variants.length > 0 ? (
              variants.map((v, i) => (
                <div key={i} className="flex justify-between items-center bg-neutral/30 p-2 rounded text-sm font-mono">
                  <span>{v.barcode}</span>
                  <span className="text-text/60">{v.weights}</span>
                </div>
              ))
            ) : <p className="text-xs text-text/50 italic">Henüz barkod eklenmemiş</p>}
          </div>

          <form onSubmit={handleAddBarcode} className="pt-2 flex gap-2">
            <input 
              type="text" 
              placeholder="Barkod" 
              className="flex-1 px-3 py-1.5 text-sm border border-neutral/20 rounded focus:ring-1 focus:ring-primary outline-none"
              value={newBarcode}
              onChange={e => setNewBarcode(e.target.value)}
            />
            <input 
              type="text" 
              placeholder="Gr/Ml/Adet" 
              className="w-24 px-3 py-1.5 text-sm border border-neutral/20 rounded focus:ring-1 focus:ring-primary outline-none"
              value={newWeight}
              onChange={e => setNewWeight(e.target.value)}
            />
            <button 
              type="submit"
              disabled={isCreatingVariant || !newBarcode || !newWeight}
              className="px-3 py-1.5 bg-primary/10 text-primary rounded text-xs font-bold hover:bg-primary/20 disabled:opacity-50"
            >
              Ekle
            </button>
          </form>
        </div>
      </div>

      {/* Images Section */}
      <div className="bg-white rounded-xl shadow-sm border border-primary/10 p-6 space-y-4">
        <div className="flex items-center justify-between border-b border-primary/5 pb-2">
          <h3 className="text-lg font-semibold text-text">Ürün Görselleri</h3>
        </div>
        <div className="flex flex-wrap gap-4 items-end">
          {product.imageUrls?.map((url, i) => (
            <div key={`existing-${i}`} className="relative group">
              <img src={url} alt="" className="w-24 h-24 object-cover rounded-lg border border-primary/10" />
              <div className="absolute top-1 right-1 bg-green-500 text-white text-[10px] px-1 rounded">Mevcut</div>
            </div>
          ))}
          
          {preview && (
            <div className="flex flex-col gap-2">
              <div className="relative group">
                <img src={preview} alt="" className="w-24 h-24 object-cover rounded-lg border border-dashed border-primary/30" />
                <button 
                  onClick={handleRemoveFile}
                  className="absolute -top-2 -right-2 bg-red-500 text-white rounded-full p-1 shadow-md hover:bg-red-600 transition-colors"
                >
                  <svg className="w-3 h-3" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M6 18L18 6M6 6l12 12" />
                  </svg>
                </button>
                <div className="absolute top-1 right-1 bg-primary text-white text-[10px] px-1 rounded">Seçildi</div>
              </div>
              <button 
                onClick={handleUploadImage}
                disabled={isUploading}
                className="w-24 py-1 bg-[#52796F] text-white rounded text-[10px] font-bold hover:bg-[#3d5a52] transition-colors disabled:opacity-50"
              >
                {isUploading ? '...' : 'Şimdi Yükle'}
              </button>
            </div>
          )}

          {!selectedFile && (
            <label className="w-24 h-24 flex flex-col items-center justify-center border-2 border-dashed border-primary/20 rounded-lg cursor-pointer hover:bg-neutral/30 transition-colors">
              <svg className="w-6 h-6 text-primary/40" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M12 4v16m8-8H4" />
              </svg>
              <span className="text-[10px] text-text/50 mt-1">Görsel Seç</span>
              <input type="file" className="hidden" accept="image/*" onChange={handleFileChange} />
            </label>
          )}
        </div>
      </div>
    </div>
  );
};

export default ProductReview;
