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
    public class WriteRepositoryNoSQL<T> : IWriteRepositoryNoSQL<T> where T : BaseEntity
    {
        private readonly IMongoCollection<T> _collection;

        public WriteRepositoryNoSQL(MongoDbContext context)
        {
            _collection = context.GetCollection<T>();
        }

        public Task AddAsync(T entity, IClientSessionHandle session = null)
        {
            // Session varsa, InsertOneAsync'in session kabul eden overload'unu çağır.
            // Yoksa, normal (transaction'sız) overload'unu çağır.
            return session != null
                ? _collection.InsertOneAsync(session, entity)
                : _collection.InsertOneAsync(entity);
        }

        public Task AddManyAsync(IEnumerable<T> entities, IClientSessionHandle session = null)
        {
            return session != null
                ? _collection.InsertManyAsync(session, entities)
                : _collection.InsertManyAsync(entities);
        }


        public Task<ReplaceOneResult> UpdateAsync(string id, T entity, IClientSessionHandle session = null)
        {
            var idFilter = Builders<T>.Filter.Eq("_id", id);

            return session != null
                ? _collection.ReplaceOneAsync(session, idFilter, entity)
                : _collection.ReplaceOneAsync(idFilter, entity);
        }

        public Task<DeleteResult> DeleteAsync(string id, IClientSessionHandle session = null)
        {
            var idFilter = Builders<T>.Filter.Eq("_id", id);

            return session != null
                ? _collection.DeleteOneAsync(session, idFilter)
                : _collection.DeleteOneAsync(idFilter);
        }

        public Task<DeleteResult> DeleteRangeAsync(Expression<Func<T, bool>> predicate, IClientSessionHandle session = null)
        {
            return session != null
                ? _collection.DeleteManyAsync(session, predicate)
                : _collection.DeleteManyAsync(predicate);
        }
    }
}
