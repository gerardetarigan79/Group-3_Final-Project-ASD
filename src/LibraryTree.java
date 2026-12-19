package src;
class LibraryTree {
    TreeNode root;

    LibraryTree(){
        root = new TreeNode("Library");
    }

    public TreeNode addCategory(String name){
        TreeNode category = new TreeNode(name);
        root.children.add(category);
        return category;
    }

    public TreeNode addShelf(TreeNode category, char fromLetter, char toLetter){
        TreeNode shelf = new TreeNode(fromLetter, toLetter);
        category.children.add(shelf);
        return shelf;
    }

    public TreeNode addSide(TreeNode shelf, String sideName, char fromLetter, char toLetter, int index){
        TreeNode side = new TreeNode(sideName, fromLetter, toLetter, index);
        shelf.children.add(side);
        return side;
    }

    // Finds a category by name (trimmed, case-insensitive). O(categories)
    public TreeNode findCategory(String name){
        if(name == null){
            return null;
        }
        String wanted = name.trim();
        for(int i = 0; i < root.children.size(); i++){
            TreeNode category = root.children.get(i);
            if(category.name.equalsIgnoreCase(wanted)){
                return category;
            }
        }
        return null;
    }

    // Step 1: the shelf in a category whose letter range holds the letter. O(shelves)
    public TreeNode findShelf(TreeNode category, char letter){
        return findChild(category, letter);
    }

    // Step 2: the side (Front / Back) of a shelf that holds the letter. O(2)
    public TreeNode findSide(TreeNode shelf, char letter){
        return findChild(shelf, letter);
    }

    // Child of parent whose letter range holds the letter, or null. O(children)
    private TreeNode findChild(TreeNode parent, char letter){
        if(parent == null){
            return null;
        }
        for(int i = 0; i < parent.children.size(); i++){
            TreeNode child = parent.children.get(i);
            if(child.containsLetter(letter)){
                return child;
            }
        }
        return null;
    }

    // Walks the whole tree for other sides served by the same pathway node,
    // e.g. "Science A-F Front". Returns "" if none. O(nodes)
    public String describeSharedSides(TreeNode target){
        String text = "";
        for(int i = 0; i < root.children.size(); i++){
            TreeNode category = root.children.get(i);
            for(int j = 0; j < category.children.size(); j++){
                TreeNode shelf = category.children.get(j);
                for(int k = 0; k < shelf.children.size(); k++){
                    TreeNode side = shelf.children.get(k);
                    if(side != target && side.graphIndex == target.graphIndex){
                        if(text.length() > 0){
                            text += ", ";
                        }
                        text += category.name + " " + shelf.name + " " + side.name;
                    }
                }
            }
        }
        return text;
    }

    public String listCategories(){
        String text = "";
        for(int i = 0; i < root.children.size(); i++){
            if(i > 0){
                text += ", ";
            }
            text += root.children.get(i).name;
        }
        return text;
    }

    // Prints the hierarchy with a recursive pre-order traversal. O(nodes)
    // locationNames are the graph's node names, used to show each side's pathway stop
    public void printTree(String[] locationNames){
        System.out.println(root.name);
        for(int i = 0; i < root.children.size(); i++){
            boolean last = (i == root.children.size() - 1);
            printHelper(root.children.get(i), "", last, locationNames);
        }
    }

    private void printHelper(TreeNode node, String prefix, boolean isLast, String[] locationNames){
        String label = node.name;
        if(node.isSide()){
            int count = node.books.size();
            label = String.format("%-5s %s", node.name, node.range());
            label += " (" + count + (count == 1 ? " book)" : " books)");
            label += " @ " + locationNames[node.graphIndex];
        }
        System.out.println(prefix + (isLast ? "`-- " : "+-- ") + label);

        String childPrefix = prefix + (isLast ? "    " : "|   ");
        for(int i = 0; i < node.children.size(); i++){
            boolean last = (i == node.children.size() - 1);
            printHelper(node.children.get(i), childPrefix, last, locationNames);
        }
    }
}
