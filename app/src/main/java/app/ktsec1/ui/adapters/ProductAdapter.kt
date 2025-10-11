package app.ktsec1.ui.adapters

        import android.view.LayoutInflater
        import android.view.View
        import android.view.ViewGroup
        import android.widget.TextView
        import androidx.recyclerview.widget.RecyclerView
        import app.ktsec1.data.model.Product

        class ProductAdapter : RecyclerView.Adapter<ProductAdapter.ProductViewHolder>() {
            private var products: List<Product> = emptyList()

            fun submitList(list: List<Product>) {
                products = list
                notifyDataSetChanged()
            }

            override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductViewHolder {
                val view = LayoutInflater.from(parent.context)
                    .inflate(android.R.layout.simple_list_item_1, parent, false)
                return ProductViewHolder(view)
            }

            override fun onBindViewHolder(holder: ProductViewHolder, position: Int) {
                holder.textView.text = products[position].name
            }

            override fun getItemCount(): Int = products.size

            class ProductViewHolder(view: View) : RecyclerView.ViewHolder(view) {
                val textView: TextView = view.findViewById(android.R.id.text1)
            }
        }