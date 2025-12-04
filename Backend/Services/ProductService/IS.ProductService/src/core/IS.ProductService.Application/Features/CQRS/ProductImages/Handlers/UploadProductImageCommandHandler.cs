using IS.ProductService.Application.Abstractions;
using IS.ProductService.Application.Features.CQRS.Product.Commands;
using IS.ProductService.Application.Features.CQRS.ProductImages.Commands;
using IS.ProductService.Application.IRepositories.Postgre;
using IS.ProductService.Application.IRepositories.SQL;
using IS.ProductService.Domain.Entities;
using MediatR;
using System;
using System.Collections.Generic;
using System.Linq;
using System.Text;
using System.Threading.Tasks;

namespace IS.ProductService.Application.Features.CQRS.ProductImages.Handlers
{
    public class UploadProductImageCommandHandler : IRequestHandler<UploadProductImageCommand>
    {
        private readonly IImageService _imageService;
        private readonly IWriteRepositorySQL<ProductImage> _productImageRepository;
        private readonly IUnitOfWork _unitOfWork;

        public UploadProductImageCommandHandler(IImageService imageService, IWriteRepositorySQL<ProductImage> productImageRepository, IUnitOfWork unitOfWork)
        {
            _imageService = imageService;
            _productImageRepository = productImageRepository;
            _unitOfWork = unitOfWork;
        }

        public async Task Handle(UploadProductImageCommand request, CancellationToken cancellationToken)
        {
            if (request.Image != null && request.Image.Length > 0)
            {
                string imageUrl = await _imageService.UploadAsync(request.Image, "products");

                var productImage = new ProductImage
                {
                    ProductId = request.ProductId,
                    ImageUrl = imageUrl,
                    Order = 1
                };

                await _productImageRepository.AddAsync(productImage);
                await _unitOfWork.SaveChangesAsync(cancellationToken);
            }
        }
    }
}
