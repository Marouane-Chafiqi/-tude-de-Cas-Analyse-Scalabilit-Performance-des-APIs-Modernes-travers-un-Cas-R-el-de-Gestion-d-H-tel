import { ApolloServer } from '@apollo/server';
import { startStandaloneServer } from '@apollo/server/standalone';
import pg from 'pg';
const pool = new pg.Pool({ host: 'db', user: 'hotel', password: 'hotel', database: 'hotel', max: 20 });
const fields = 'nom:String! prenom:String! email:String! telephone:String! chambreId:Int! dateDebut:String! dateFin:String! preferences:String!';
const typeDefs = `type Reservation { id:ID! ${fields} } input ReservationInput { ${fields} }
type Query { reservation(id:ID!): Reservation }
type Mutation { create(r:ReservationInput!): Reservation update(id:ID!, r:ReservationInput!): Reservation delete(id:ID!): Boolean }`;
const get = async (id, db = pool) => (await db.query(`SELECT r.id,c.nom,c.prenom,c.email,c.telephone,r.chambre_id AS "chambreId",r.date_debut::text AS "dateDebut",r.date_fin::text AS "dateFin",r.preferences FROM reservation r JOIN client c ON c.id=r.client_id WHERE r.id=$1`, [id])).rows[0];
async function tx(fn) {
  const db = await pool.connect();
  try { await db.query('BEGIN'); const v = await fn(db); await db.query('COMMIT'); return v; }
  catch (e) { await db.query('ROLLBACK'); throw e; }
  finally { db.release(); }
}
const client = async (db, r) => (await db.query('INSERT INTO client(nom,prenom,email,telephone) VALUES($1,$2,$3,$4) ON CONFLICT(email) DO UPDATE SET nom=EXCLUDED.nom, prenom=EXCLUDED.prenom, telephone=EXCLUDED.telephone RETURNING id', [r.nom, r.prenom, r.email, r.telephone])).rows[0].id;
const resolvers = {
  Query: { reservation: (_, { id }) => get(id) },
  Mutation: {
    create: (_, { r }) => tx(async db => {
      const q = await db.query('INSERT INTO reservation(client_id,chambre_id,date_debut,date_fin,preferences) VALUES($1,$2,$3::date,$4::date,$5) RETURNING id', [await client(db, r), r.chambreId, r.dateDebut, r.dateFin, r.preferences]);
      return get(q.rows[0].id, db);
    }),
    update: (_, { id, r }) => tx(async db => {
      await db.query('UPDATE reservation SET client_id=$1,chambre_id=$2,date_debut=$3::date,date_fin=$4::date,preferences=$5 WHERE id=$6', [await client(db, r), r.chambreId, r.dateDebut, r.dateFin, r.preferences, id]);
      return get(id, db);
    }),
    delete: async (_, { id }) => (await pool.query('DELETE FROM reservation WHERE id=$1', [id])).rowCount > 0,
  },
};
await startStandaloneServer(new ApolloServer({ typeDefs, resolvers }), { listen: { port: 4000 } });
