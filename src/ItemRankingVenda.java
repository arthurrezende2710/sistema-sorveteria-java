import java.math.*;
import java.nio.file.*;
import java.io.*;
import java.time.*;
import java.util.*;
import java.util.stream.*;

class ItemRankingVenda {final String nomeProduto;final int quantidadeVendida;ItemRankingVenda(String n,int q){nomeProduto=n;quantidadeVendida=q;}public String toString(){return nomeProduto+" ("+quantidadeVendida+")";}}
