import pandas as pd
import gzip  # .gz için

# Dosya yolu
file_path = r"C:\Users\Arda\Downloads\en.openfoodfacts.org.products.csv\en.openfoodfacts.org.products.csv"
is_gz = file_path.endswith('.gz')  # Otomatik kontrol

# Chunk'larla oku ve filtrele
turkey_products = []
chunk_size = 100000

if is_gz:
    # .gz ise
    with gzip.open(file_path, 'rt', encoding='utf-8') as f:
        for chunk in pd.read_csv(f, sep='\t', chunksize=chunk_size,
                                 engine='python', on_bad_lines='skip',
                                 quoting=3, doublequote=False):  # Quote sorunları için
            turkey_chunk = chunk[chunk['countries'].str.contains('turkey|Turkey', na=False, case=False)]
            if not turkey_chunk.empty:
                turkey_products.append(turkey_chunk)
else:
    # Normal CSV/TSV
    for chunk in pd.read_csv(file_path, sep='\t', chunksize=chunk_size,
                             engine='python', on_bad_lines='skip',
                             quoting=3, doublequote=False):  # Anahtar ekleme: QUOTE_NONE ve no doublequote
        turkey_chunk = chunk[chunk['countries'].str.contains('turkey|Turkey', na=False, case=False)]
        if not turkey_chunk.empty:
            turkey_products.append(turkey_chunk)

# Birleştir ve kaydet
if turkey_products:
    df_turkey = pd.concat(turkey_products, ignore_index=True)
    output_path = 'turkey_openfoodfacts_products.csv'
    df_turkey.to_csv(output_path, index=False, sep='\t')
    print(f"Türkiye ürünleri kaydedildi: {len(df_turkey)} satır, {len(df_turkey.columns)} sütun.")
    print(df_turkey.head())  # Örnek göster
    print(f"Çıktı dosyası: {output_path}")
    
    # Ek: Sütun özeti
    print("\nTürkiye verisi özeti (countries dağılımı):")
    print(df_turkey['countries'].value_counts().head())
else:
    print("Hiç Türkiye ürünü bulunamadı – filtreyi kontrol et veya dosya yolunu doğrula.")