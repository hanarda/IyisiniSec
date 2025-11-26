using Amazon.Runtime;
using Amazon.S3;
using Amazon.S3.Transfer;
using IS.ProductService.Application.Abstractions;
using Microsoft.AspNetCore.Http;
using Microsoft.Extensions.Configuration;
using System;
using System.Collections.Generic;
using System.Linq;
using System.Text;
using System.Threading.Tasks;

namespace IS.ProductService.Infrastructure.Services
{
    public class CloudflareImageService : IImageService
    {
        private readonly IConfiguration _configuration;
        private readonly IAmazonS3 _s3Client;

        public CloudflareImageService(IAmazonS3 s3Client, IConfiguration configuration)
        {
            _configuration = configuration;
            _s3Client = s3Client;
        }
        public async Task<string> UploadAsync(IFormFile file, string folderName)
        {
            if (file == null || file.Length == 0)
            {
                throw new ArgumentException("Dosya bulunamadı veya boyutu 0.");
            }

            var bucketName = _configuration["R2Configuration:BucketName"];
            var publicUrl = _configuration["R2Configuration:PublicUrl"];

            var fileExtension = Path.GetExtension(file.FileName);
            var uniqueName = $"{Guid.NewGuid()}{fileExtension}";
            var objectKey = $"{folderName}/{uniqueName}";

            using var newMemoryStream = new MemoryStream();
            await file.CopyToAsync(newMemoryStream);

            var uploadRequest = new TransferUtilityUploadRequest
            {
                InputStream = newMemoryStream,
                Key = objectKey,
                BucketName = bucketName,
                DisablePayloadSigning = true
            };

            // TransferUtility'ye hazır client'ı veriyoruz
            var fileTransferUtility = new TransferUtility(_s3Client);
            await fileTransferUtility.UploadAsync(uploadRequest);

            return $"{publicUrl}/{objectKey}";
        }
    }
}
