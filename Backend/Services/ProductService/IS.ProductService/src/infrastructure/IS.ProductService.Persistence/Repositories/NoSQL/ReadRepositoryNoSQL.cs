using IS.ProductService.Application.IRepositories.NoSQL;
using IS.ProductService.Domain.Entities.Commons;
using IS.ProductService.Persistence.Context;
using MongoDB.Driver;
using System;
using System.Collections.Generic;
using System.Linq;
using System.Linq.Expressions;
using System.Text;
using System.Threading.Tasks;

namespace IS.ProductService.Persistence.Repositories.NoSQL
{
    public class ReadRepositoryNoSQL<T> : IReadRepositoryNoSQL<T> where T : BaseEntity
    {
        private readonly IMongoCollection<T> _collection;

        public ReadRepositoryNoSQL(MongoDbContext context)
        {
            _collection = context.GetCollection<T>();
        }

        public Task<T?> GetByIdAsync(string id)
            => _collection.Find(Builders<T>.Filter.Eq("_id", id)).FirstOrDefaultAsync();

        public Task<T?> GetAsync(Expression<Func<T, bool>> predicate)
            => _collection.Find(predicate).FirstOrDefaultAsync();

        public async Task<IEnumerable<T>> FindAsync(Expression<Func<T, bool>> predicate)
            => await _collection.Find(predicate).ToListAsync();

        public async Task<IEnumerable<T>> FindAsync(FilterDefinition<T> filter)
            => await _collection.Find(filter).ToListAsync();

        public async Task<IEnumerable<T>> GetAllAsync()
            => await _collection.Find(_ => true).ToListAsync();

        public async Task<List<T>> GetByIdsAsync(IEnumerable<string> ids)
        {
            // Veritabanındaki "Id" alanının (t => t.Id),
            // kendisine verilen "ids" listesi içinde olup olmadığını kontrol eder.
            // Bu, MongoDB'de "$in" sorgusuna dönüşür.
            var filter = Builders<T>.Filter.In(t => t.Id, ids);

            // Filtreyi kullanarak veritabanında asenkron olarak arama yapar.
            var cursor = await _collection.FindAsync(filter);
            return await cursor.ToListAsync();
        }
    }
}
