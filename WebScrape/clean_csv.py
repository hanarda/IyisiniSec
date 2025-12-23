import pandas as pd
file_path = r"c:\Users\Umutl\Belgeler\GitHub\IyisiniSec\WebScrape\newmigros_filtered_products.csv"
try:
    df = pd.read_csv(file_path)
    if "Barcode" in df.columns:
        df = df.drop(columns=["Barcode"])
        df.to_csv(file_path, index=False, encoding="utf-8-sig")
        print("Barcode column removed successfully.")
    else:
        print("Barcode column not found.")
except Exception as e:
    print(f"Error: {e}")
