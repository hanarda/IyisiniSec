import pandas as pd

# Dosya yolu
file_path = r"C:\Users\Arda\Downloads\en.openfoodfacts.org.products.csv\en.openfoodfacts.org.products.csv"

# Chunk'larla oku (büyük dosya için)
chunk_size = 100000
min_code = float('inf')
max_code = float('-inf')
total_count = 0
unique_codes = set()
duplicate_count = 0

for chunk in pd.read_csv(file_path, sep='\t', usecols=['code'], chunksize=chunk_size, dtype={'code': 'str'}):  # String olarak oku (barkod için güvenli)
    total_count += len(chunk)
    current_min = pd.to_numeric(chunk['code'], errors='coerce').min()
    current_max = pd.to_numeric(chunk['code'], errors='coerce').max()
    min_code = min(min_code, current_min) if pd.notna(current_min) else min_code
    max_code = max(max_code, current_max) if pd.notna(current_max) else max_code
    # Unique ekle (set ile, ama bellek için ilk 1M unique sınırlı tut)
    valid_codes = chunk['code'][chunk['code'].str.isnumeric()]  # Sadece numeric olanları al
    unique_codes.update(valid_codes.unique()[:10000])  # Örnekleme
    # Duplike kontrol (chunk bazlı)
    duplicate_count += chunk['code'].duplicated().sum()

unique_count = len(unique_codes)

print(f"Toplam ürün sayısı: {total_count:,}")
print(f"Min code: {min_code}")
print(f"Max code: {max_code}")
print(f"Tahmini unique code sayısı: {unique_count:,} (örnekleme ile)")
print(f"Duplike code sayısı (chunk'larda): {duplicate_count}")

# İlk 10 code örneği
first_chunk = pd.read_csv(file_path, sep='\t', usecols=['code'], nrows=10, dtype={'code': 'str'})
print("\nİlk 10 code örneği:")
print(first_chunk['code'].tolist())