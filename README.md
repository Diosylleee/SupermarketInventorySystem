# Supermarket Inventory Management System

## Project Overview

A Java-based Supermarket Inventory Management System designed to manage supermarket products, monitor stock levels, and identify items that need replenishment.

## Sorting Algorithm Used

**Merge Sort**

Merge Sort is implemented to organize inventory entries according to:

- Product Name – Alphabetical order (A–Z).
- Unit Price – Lowest to highest or highest to lowest.
- Current Stock – Lowest to highest or highest to lowest.

### How Merge Sort Works

1. Divide the list into two halves.
2. Continue dividing each half until each list contains one item.
3. Compare the items from the divided lists.
4. Merge the lists back together in sorted order.

## Dataset Information

The project uses historical supermarket inventory data with the following characteristics:

- Historical records: 54,916 rows
- Unique product names: 2,109
- Physical stores: 5
- Store types: Urban and Suburban
- Historical coverage: July 6, 2026 – October 4, 2026

### Dataset Fields

1. Date
2. Store ID
3. SKU ID
4. Product Name
5. Category
6. Supplier Name
7. Store Type
8. Unit Price
9. Closing Stock
10. Reorder Point

Historical records are consolidated to produce current stock entries by product and store type.

## Main Features

- View and search inventory entries.
- Filter products by store type.
- Sort inventory using Merge Sort.
- Add, edit, and delete products.
- Restock products.
- Identify products needing replenishment.
- Save updated inventory records.
- View inventory dashboard summaries.

## Technologies Used

- Java
- jGRASP
- CSV Dataset
